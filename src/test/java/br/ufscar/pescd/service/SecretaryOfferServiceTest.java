package br.ufscar.pescd.service;

import br.ufscar.pescd.dto.ImportStudentsResponse;
import br.ufscar.pescd.dto.OfferDetailsResponse;
import br.ufscar.pescd.dto.OfferForm;
import br.ufscar.pescd.dto.OfferStudentDetailsResponse;
import br.ufscar.pescd.dto.OfferSummaryResponse;
import br.ufscar.pescd.dto.SecretaryCloseOfferPreviewResponse;
import br.ufscar.pescd.dto.StudentForm;
import br.ufscar.pescd.dto.UserSummaryResponse;
import br.ufscar.pescd.entity.Offer;
import br.ufscar.pescd.entity.OfferStudent;
import br.ufscar.pescd.entity.StatusChangeLog;
import br.ufscar.pescd.entity.User;
import br.ufscar.pescd.enums.OfferStatus;
import br.ufscar.pescd.enums.StudentOfferStatus;
import br.ufscar.pescd.enums.UserRole;
import br.ufscar.pescd.repository.OfferRepository;
import br.ufscar.pescd.repository.OfferStudentRepository;
import br.ufscar.pescd.repository.StatusChangeLogRepository;
import br.ufscar.pescd.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecretaryOfferServiceTest {

    private static final Long OFFER_ID = 1L;
    private static final Long PROFESSOR_ID = 20L;
    private static final String SECRETARIO = "secretario";
    private static final String CSV_HEADER = "RA,NOME_COMPLETO,EMAIL\n";

    @Mock
    private OfferRepository offerRepository;

    @Mock
    private OfferStudentRepository offerStudentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private StatusChangeLogRepository statusChangeLogRepository;

    @Mock
    private OfferApiMapper offerApiMapper;

    @InjectMocks
    private SecretaryOfferService service;

    private Offer offer;

    @BeforeEach
    void setUp() {
        offer = new Offer();
        offer.setId(OFFER_ID);
        offer.setName("Desenvolvimento Web I");
        offer.setSemester("2026/2");
        offer.setStatus(OfferStatus.EM_ANDAMENTO);
    }

    // Consultas

    @Test
    void listaOfertasOrdenadasPeloSemestre() {
        when(offerRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of(offer));

        assertThat(service.listOffers()).containsExactly(offer);
    }

    @Test
    void listaOfertasDaApiConverteCadaOferta() {
        OfferSummaryResponse summary = mock(OfferSummaryResponse.class);
        when(offerRepository.findAllByOrderBySemesterDesc()).thenReturn(List.of(offer));
        when(offerApiMapper.toOfferSummary(offer)).thenReturn(summary);

        assertThat(service.listOffersForApi()).containsExactly(summary);
    }

    @Test
    void buscaOfertaExistente() {
        givenOfferExists();

        assertThat(service.getOffer(OFFER_ID)).isSameAs(offer);
    }

    @Test
    void buscarOfertaInexistenteLancaExcecao() {
        when(offerRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getOffer(99L));

        assertThat(ex.getMessage()).isEqualTo("Oferta não encontrada.");
    }

    @Test
    void listaAlunosInscritosNaOferta() {
        givenOfferExists();
        OfferStudent inscricao = enrollment(5L, offer);
        when(offerStudentRepository.findByOffer(offer)).thenReturn(List.of(inscricao));

        assertThat(service.getOfferStudents(OFFER_ID)).containsExactly(inscricao);
    }

    @Test
    void detalhesDaOfertaNaApiTrazemOsAlunosInscritos() {
        givenOfferExists();
        OfferStudent inscricao = enrollment(5L, offer);
        OfferDetailsResponse details = mock(OfferDetailsResponse.class);
        when(offerStudentRepository.findByOffer(offer)).thenReturn(List.of(inscricao));
        when(offerApiMapper.toOfferDetails(offer, List.of(inscricao))).thenReturn(details);

        assertThat(service.getOfferDetailsForApi(OFFER_ID)).isSameAs(details);
    }

    @Test
    void detalhesDoAlunoDaOfertaNaApiUsamOMapper() {
        givenOfferExists();
        OfferStudent inscricao = enrollment(5L, offer);
        OfferStudentDetailsResponse details = mock(OfferStudentDetailsResponse.class);
        when(offerStudentRepository.findById(5L)).thenReturn(Optional.of(inscricao));
        when(offerApiMapper.toOfferStudentDetails(inscricao)).thenReturn(details);

        assertThat(service.getStudentDetailsForApi(OFFER_ID, 5L)).isSameAs(details);
    }

    @Test
    void detalhesDeAlunoDeOutraOfertaLancamExcecao() {
        givenOfferExists();
        Offer outraOferta = new Offer();
        outraOferta.setId(2L);
        when(offerStudentRepository.findById(5L)).thenReturn(Optional.of(enrollment(5L, outraOferta)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getStudentDetailsForApi(OFFER_ID, 5L));

        assertThat(ex.getMessage()).isEqualTo("O aluno informado não pertence a esta oferta.");
        verify(offerApiMapper, never()).toOfferStudentDetails(any());
    }

    @Test
    void buscarAlunoDaOfertaInexistenteLancaExcecao() {
        when(offerStudentRepository.findById(5L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getOfferStudent(5L));

        assertThat(ex.getMessage()).isEqualTo("Aluno da oferta não encontrado.");
    }

    @Test
    void logsDoAlunoVemEmOrdemCronologica() {
        OfferStudent inscricao = enrollment(5L, offer);
        StatusChangeLog log = new StatusChangeLog();
        when(offerStudentRepository.findById(5L)).thenReturn(Optional.of(inscricao));
        when(statusChangeLogRepository.findByOfferStudentOrderByChangedAtAsc(inscricao)).thenReturn(List.of(log));

        assertThat(service.getStudentLogs(5L)).containsExactly(log);
    }

    @Test
    void listaApenasProfessores() {
        User professor = professor();
        when(userRepository.findByRole(UserRole.PROFESSOR)).thenReturn(List.of(professor));

        assertThat(service.listProfessors()).containsExactly(professor);
    }

    @Test
    void listaProfessoresDaApiConverteCadaProfessor() {
        User professor = professor();
        UserSummaryResponse summary = new UserSummaryResponse(PROFESSOR_ID, "André Endo", "aendo@ufscar.br", "aendo");
        when(userRepository.findByRole(UserRole.PROFESSOR)).thenReturn(List.of(professor));
        when(offerApiMapper.toUserSummary(professor)).thenReturn(summary);

        assertThat(service.listProfessorsForApi()).containsExactly(summary);
    }

    // S.01 - criar oferta

    @Test
    void criaOfertaEmAndamentoComProfessorECriador() {
        User professor = professor();
        User secretario = user(30L, SECRETARIO, UserRole.SECRETARIO);
        givenProfessorAndCreator(professor, secretario);

        Offer criada = service.createOffer(offerForm(" Desenvolvimento Web I "), SECRETARIO);

        assertThat(criada.getName()).isEqualTo("Desenvolvimento Web I");
        assertThat(criada.getSemester()).isEqualTo("2026/2");
        assertThat(criada.getStartDate()).isEqualTo(LocalDate.of(2026, 8, 1));
        assertThat(criada.getEndDate()).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(criada.getStatus()).isEqualTo(OfferStatus.EM_ANDAMENTO);
        assertThat(criada.getResponsibleProfessor()).isSameAs(professor);
        assertThat(criada.getCreatedBy()).isSameAs(secretario);
        verify(offerRepository).save(criada);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void nomeEmBrancoEhMontadoAPartirDoSemestre(String nome) {
        givenProfessorAndCreator(professor(), user(30L, SECRETARIO, UserRole.SECRETARIO));

        Offer criada = service.createOffer(offerForm(nome), SECRETARIO);

        assertThat(criada.getName()).isEqualTo("Oferta PESCD 2026/2");
    }

    @Test
    void nomeNuloEhMontadoAPartirDoSemestre() {
        givenProfessorAndCreator(professor(), user(30L, SECRETARIO, UserRole.SECRETARIO));

        Offer criada = service.createOffer(offerForm(null), SECRETARIO);

        assertThat(criada.getName()).isEqualTo("Oferta PESCD 2026/2");
    }

    @Test
    void criarOfertaComProfessorInexistenteLancaExcecao() {
        when(userRepository.findById(PROFESSOR_ID)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createOffer(offerForm("Oferta"), SECRETARIO));

        assertThat(ex.getMessage()).isEqualTo("Professor responsável inválido.");
        verify(offerRepository, never()).save(any());
    }

    @Test
    void criarOfertaComResponsavelQueNaoEhProfessorLancaExcecao() {
        when(userRepository.findById(PROFESSOR_ID))
                .thenReturn(Optional.of(user(PROFESSOR_ID, "lferreira", UserRole.ALUNO)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createOffer(offerForm("Oferta"), SECRETARIO));

        assertThat(ex.getMessage()).isEqualTo("Professor responsável inválido.");
        verify(offerRepository, never()).save(any());
    }

    @Test
    void criarOfertaComCriadorInexistenteLancaExcecao() {
        when(userRepository.findById(PROFESSOR_ID)).thenReturn(Optional.of(professor()));
        when(userRepository.findByUsername(SECRETARIO)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createOffer(offerForm("Oferta"), SECRETARIO));

        assertThat(ex.getMessage()).isEqualTo("Usuário criador não encontrado.");
        verify(offerRepository, never()).save(any());
    }

    @Test
    void criarOfertaNaApiComDataDeFimDepoisDoInicioRetornaResumo() {
        givenProfessorAndCreator(professor(), user(30L, SECRETARIO, UserRole.SECRETARIO));
        OfferSummaryResponse summary = mock(OfferSummaryResponse.class);
        when(offerApiMapper.toOfferSummary(any(Offer.class))).thenReturn(summary);
        OfferForm form = offerForm("Oferta");
        form.setStartDate(LocalDate.of(2026, 8, 1));
        form.setEndDate(LocalDate.of(2026, 8, 2));

        assertThat(service.createOfferForApi(form, SECRETARIO)).isSameAs(summary);
    }

    @Test
    void criarOfertaNaApiComDataDeFimIgualAoInicioLancaExcecao() {
        OfferForm form = offerForm("Oferta");
        form.setEndDate(form.getStartDate());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createOfferForApi(form, SECRETARIO));

        assertThat(ex.getMessage()).isEqualTo("A data de fim deve ser depois da data de início.");
        verify(offerRepository, never()).save(any());
    }

    @Test
    void criarOfertaNaApiComDataDeFimAntesDoInicioLancaExcecao() {
        OfferForm form = offerForm("Oferta");
        form.setEndDate(form.getStartDate().minusDays(1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createOfferForApi(form, SECRETARIO));

        assertThat(ex.getMessage()).isEqualTo("A data de fim deve ser depois da data de início.");
        verify(offerRepository, never()).save(any());
    }

    @Test
    void criarOfertaNaApiSemDataDeInicioNaoComparaAsDatas() {
        givenProfessorAndCreator(professor(), user(30L, SECRETARIO, UserRole.SECRETARIO));
        OfferForm form = offerForm("Oferta");
        form.setStartDate(null);

        service.createOfferForApi(form, SECRETARIO);

        verify(offerRepository).save(any(Offer.class));
    }

    @Test
    void criarOfertaNaApiSemDataDeFimNaoComparaAsDatas() {
        givenProfessorAndCreator(professor(), user(30L, SECRETARIO, UserRole.SECRETARIO));
        OfferForm form = offerForm("Oferta");
        form.setEndDate(null);

        service.createOfferForApi(form, SECRETARIO);

        verify(offerRepository).save(any(Offer.class));
    }

    // S.02 - adicionar aluno manualmente

    @Test
    void adicionarAlunoNovoCriaUsuarioComEmailComoLoginERaComoSenha() {
        givenOfferExists();
        StudentForm form = studentForm("Maria Souza", "maria@estudante.ufscar.br", "800123");
        when(userRepository.findByEmail("maria@estudante.ufscar.br")).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("maria@estudante.ufscar.br")).thenReturn(false);
        when(passwordEncoder.encode("800123")).thenReturn("hash-do-ra");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.addStudent(OFFER_ID, form);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User criado = userCaptor.getValue();
        assertThat(criado.getFullName()).isEqualTo("Maria Souza");
        assertThat(criado.getEmail()).isEqualTo("maria@estudante.ufscar.br");
        assertThat(criado.getUsername()).isEqualTo("maria@estudante.ufscar.br");
        assertThat(criado.getPassword()).isEqualTo("hash-do-ra");
        assertThat(criado.getRole()).isEqualTo(UserRole.ALUNO);
        assertThat(criado.getEnabled()).isTrue();
        assertEnrolled(criado);
    }

    @Test
    void adicionarAlunoJaCadastradoApenasMatriculaNaOferta() {
        givenOfferExists();
        User aluno = user(7L, "msouza", UserRole.ALUNO);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(aluno));

        service.addStudent(OFFER_ID, studentForm("Maria Souza", "msouza@estudante.ufscar.br", "800123"));

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
        assertEnrolled(aluno);
    }

    @Test
    void adicionarAlunoComEmailJaUsadoComoLoginLancaExcecao() {
        givenOfferExists();
        when(userRepository.findByEmail("x@ufscar.br")).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("x@ufscar.br")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addStudent(OFFER_ID, studentForm("X", "x@ufscar.br", "1")));

        assertThat(ex.getMessage()).isEqualTo("Já existe um usuário com este e-mail.");
        verify(userRepository, never()).save(any());
        verify(offerStudentRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = "ALUNO", mode = EnumSource.Mode.EXCLUDE)
    void adicionarUsuarioQueNaoEhAlunoLancaExcecao(UserRole role) {
        givenOfferExists();
        when(userRepository.findByEmail("aendo@ufscar.br")).thenReturn(Optional.of(user(20L, "aendo", role)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addStudent(OFFER_ID, studentForm("André", "aendo@ufscar.br", "1")));

        assertThat(ex.getMessage()).isEqualTo("O e-mail informado pertence a um usuário que não é aluno.");
        verify(offerStudentRepository, never()).save(any());
    }

    @Test
    void adicionarAlunoJaInscritoLancaExcecao() {
        givenOfferExists();
        User aluno = user(7L, "msouza", UserRole.ALUNO);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(aluno));
        when(offerStudentRepository.existsByOfferAndStudent(offer, aluno)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addStudent(OFFER_ID, studentForm("Maria", "msouza@estudante.ufscar.br", "1")));

        assertThat(ex.getMessage()).isEqualTo("Este aluno já está inscrito nesta oferta.");
        verify(offerStudentRepository, never()).save(any());
    }

    @Test
    void adicionarAlunoEmOfertaConcluidaLancaExcecao() {
        offer.setStatus(OfferStatus.CONCLUIDA);
        givenOfferExists();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.addStudent(OFFER_ID, studentForm("Maria", "m@ufscar.br", "1")));

        assertThat(ex.getMessage()).isEqualTo("A oferta está concluída e não pode mais ser alterada.");
        verify(userRepository, never()).findByEmail(any());
        verify(offerStudentRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = OfferStatus.class, names = "CONCLUIDA", mode = EnumSource.Mode.EXCLUDE)
    void adicionarAlunoEmOfertaNaoConcluidaEhPermitido(OfferStatus status) {
        offer.setStatus(status);
        givenOfferExists();
        User aluno = user(7L, "msouza", UserRole.ALUNO);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(aluno));

        service.addStudent(OFFER_ID, studentForm("Maria", "msouza@estudante.ufscar.br", "1"));

        assertEnrolled(aluno);
    }

    @Test
    void adicionarAlunoNaApiRetornaDetalhesAtualizadosDaOferta() {
        givenOfferExists();
        User aluno = user(7L, "msouza", UserRole.ALUNO);
        OfferDetailsResponse details = mock(OfferDetailsResponse.class);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(aluno));
        when(offerStudentRepository.findByOffer(offer)).thenReturn(List.of());
        when(offerApiMapper.toOfferDetails(offer, List.of())).thenReturn(details);

        OfferDetailsResponse response = service.addStudentForApi(
                OFFER_ID, studentForm("Maria", "msouza@estudante.ufscar.br", "1"));

        assertThat(response).isSameAs(details);
        assertEnrolled(aluno);
    }

    // S.02 RN-3 - importação de CSV

    @Test
    void importarCsvCadastraAlunoNovoEMatriculaAlunoExistente() {
        givenOfferExists();
        User existente = user(7L, "msouza", UserRole.ALUNO);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(existente));
        when(userRepository.findByEmail("jlima@estudante.ufscar.br")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("800002")).thenReturn("hash-do-ra");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        int inscritos = service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER
                + "800001,Maria Souza,msouza@estudante.ufscar.br\n"
                + "800002,João Lima,jlima@estudante.ufscar.br\n"));

        assertThat(inscritos).isEqualTo(2);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User novo = userCaptor.getValue();
        assertThat(novo.getFullName()).isEqualTo("João Lima");
        assertThat(novo.getUsername()).isEqualTo("jlima@estudante.ufscar.br");
        assertThat(novo.getEmail()).isEqualTo("jlima@estudante.ufscar.br");
        assertThat(novo.getPassword()).isEqualTo("hash-do-ra");
        assertThat(novo.getRole()).isEqualTo(UserRole.ALUNO);
        assertThat(novo.getEnabled()).isTrue();
        verify(offerStudentRepository, times(2)).save(any(OfferStudent.class));
    }

    @Test
    void importarCsvRemoveEspacosDosCampos() {
        givenOfferExists();
        when(userRepository.findByEmail("jlima@estudante.ufscar.br")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("800002")).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER
                + " 800002 , João Lima , jlima@estudante.ufscar.br \n"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getFullName()).isEqualTo("João Lima");
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("jlima@estudante.ufscar.br");
    }

    @Test
    void importarCsvNaoContaAlunoJaInscrito() {
        givenOfferExists();
        User inscrito = user(7L, "msouza", UserRole.ALUNO);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(inscrito));
        when(offerStudentRepository.existsByOfferAndStudent(offer, inscrito)).thenReturn(true);

        int inscritos = service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER
                + "800001,Maria Souza,msouza@estudante.ufscar.br\n"));

        assertThat(inscritos).isZero();
        verify(offerStudentRepository, never()).save(any());
    }

    @Test
    void importarCsvComEmailDeProfessorLancaExcecao() {
        givenOfferExists();
        User professor = professor();
        when(userRepository.findByEmail("aendo@ufscar.br")).thenReturn(Optional.of(professor));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER + "800001,André Endo,aendo@ufscar.br\n")));

        assertThat(ex.getMessage()).isEqualTo("O e-mail aendo@ufscar.br pertence a um usuário que não é aluno.");
        verify(offerStudentRepository, never()).save(any());
    }

    @Test
    void importarCsvIgnoraLinhasEmBranco() {
        givenOfferExists();
        User aluno = user(7L, "msouza", UserRole.ALUNO);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(aluno));

        int inscritos = service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER
                + "\n   \n800001,Maria Souza,msouza@estudante.ufscar.br\n\n"));

        assertThat(inscritos).isEqualTo(1);
    }

    @Test
    void importarCsvSoComCabecalhoNaoInscreveNinguem() {
        givenOfferExists();

        int inscritos = service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER));

        assertThat(inscritos).isZero();
        verify(userRepository, never()).findByEmail(any());
    }

    @Test
    void importarCsvComColunasFaltandoIndicaALinha() {
        givenOfferExists();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER + "800001,Maria Souza\n")));

        assertThat(ex.getMessage()).isEqualTo("Linha 2 inválida: esperado RA,NOME_COMPLETO,EMAIL.");
    }

    @ParameterizedTest
    @ValueSource(strings = {",Maria Souza,m@ufscar.br", "800001, ,m@ufscar.br", "800001,Maria Souza,"})
    void importarCsvComCampoVazioIndicaALinha(String linha) {
        givenOfferExists();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER + "\n" + linha + "\n")));

        assertThat(ex.getMessage()).isEqualTo("Linha 3 possui campos vazios.");
        verify(userRepository, never()).save(any());
    }

    @Test
    void importarCsvSemArquivoLancaExcecao() {
        givenOfferExists();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, null));

        assertThat(ex.getMessage()).isEqualTo("Selecione um arquivo CSV.");
    }

    @Test
    void importarCsvComArquivoVazioLancaExcecao() {
        givenOfferExists();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, csv("")));

        assertThat(ex.getMessage()).isEqualTo("Selecione um arquivo CSV.");
    }

    @Test
    void importarCsvSemNenhumaLinhaLancaExcecao() throws IOException {
        givenOfferExists();
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, file));

        assertThat(ex.getMessage()).isEqualTo("O arquivo CSV está vazio.");
    }

    @Test
    void falhaAoLerOCsvLancaExcecaoAmigavel() throws IOException {
        givenOfferExists();
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getInputStream()).thenThrow(new IOException("disco"));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, file));

        assertThat(ex.getMessage()).isEqualTo("Não foi possível ler o arquivo CSV.");
        assertThat(ex.getCause()).isInstanceOf(IOException.class);
    }

    @Test
    void importarCsvEmOfertaConcluidaLancaExcecao() {
        offer.setStatus(OfferStatus.CONCLUIDA);
        givenOfferExists();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.importStudentsFromCsv(OFFER_ID, csv(CSV_HEADER + "1,A,a@ufscar.br\n")));

        assertThat(ex.getMessage()).isEqualTo("A oferta está concluída e não pode mais ser alterada.");
        verify(offerStudentRepository, never()).save(any());
    }

    @Test
    void importarCsvNaApiRetornaQuantidadeEDetalhesDaOferta() {
        givenOfferExists();
        User aluno = user(7L, "msouza", UserRole.ALUNO);
        OfferDetailsResponse details = mock(OfferDetailsResponse.class);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(aluno));
        when(offerStudentRepository.findByOffer(offer)).thenReturn(List.of());
        when(offerApiMapper.toOfferDetails(offer, List.of())).thenReturn(details);

        ImportStudentsResponse response = service.importStudentsFromCsvForApi(OFFER_ID, csv(CSV_HEADER
                + "800001,Maria Souza,msouza@estudante.ufscar.br\n"));

        assertThat(response.enrolled()).isEqualTo(1);
        assertThat(response.offer()).isSameAs(details);
    }

    @Test
    void inscricaoNovaComecaComStatusNaoEnviado() {
        givenOfferExists();
        User aluno = user(7L, "msouza", UserRole.ALUNO);
        when(userRepository.findByEmail("msouza@estudante.ufscar.br")).thenReturn(Optional.of(aluno));

        service.addStudent(OFFER_ID, studentForm("Maria", "msouza@estudante.ufscar.br", "1"));

        ArgumentCaptor<OfferStudent> captor = ArgumentCaptor.forClass(OfferStudent.class);
        verify(offerStudentRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StudentOfferStatus.NAO_ENVIADO);
    }

    // S.04 - encerrar oferta

    @Test
    void previaDeEncerramentoPermiteEncerrarOfertaAguardandoSecretario() {
        offer.setStatus(OfferStatus.AGUARDANDO_ENCERRAMENTO_SECRETARIO);
        givenOfferExists();
        OfferSummaryResponse summary = mock(OfferSummaryResponse.class);
        when(offerApiMapper.toOfferSummary(offer)).thenReturn(summary);

        SecretaryCloseOfferPreviewResponse preview = service.getCloseOfferPreviewForApi(OFFER_ID);

        assertThat(preview.offer()).isSameAs(summary);
        assertThat(preview.canClose()).isTrue();
        assertThat(preview.instructions()).contains("créditos serão atribuídos");
    }

    @ParameterizedTest
    @EnumSource(value = OfferStatus.class, names = "AGUARDANDO_ENCERRAMENTO_SECRETARIO", mode = EnumSource.Mode.EXCLUDE)
    void previaDeEncerramentoNaoPermiteEncerrarEmOutrosStatus(OfferStatus status) {
        offer.setStatus(status);
        givenOfferExists();

        assertThat(service.getCloseOfferPreviewForApi(OFFER_ID).canClose()).isFalse();
    }

    @Test
    void encerrarOfertaAguardandoSecretarioConcluiERegistraSecretarioEHorario() {
        offer.setStatus(OfferStatus.AGUARDANDO_ENCERRAMENTO_SECRETARIO);
        givenOfferExists();
        User secretario = user(30L, SECRETARIO, UserRole.SECRETARIO);
        when(userRepository.findByUsername(SECRETARIO)).thenReturn(Optional.of(secretario));
        when(offerRepository.save(offer)).thenReturn(offer);
        LocalDateTime antes = LocalDateTime.now();

        Offer encerrada = service.closeOffer(OFFER_ID, SECRETARIO);

        assertThat(encerrada.getStatus()).isEqualTo(OfferStatus.CONCLUIDA);
        assertThat(encerrada.getClosedAt()).isBetween(antes, LocalDateTime.now());
        assertThat(encerrada.getClosedBy()).isSameAs(secretario);
        verify(offerRepository).save(offer);
    }

    @Test
    void encerrarOfertaSemUsuarioNaoRegistraQuemEncerrou() {
        offer.setStatus(OfferStatus.AGUARDANDO_ENCERRAMENTO_SECRETARIO);
        givenOfferExists();

        service.closeOffer(OFFER_ID);

        assertThat(offer.getStatus()).isEqualTo(OfferStatus.CONCLUIDA);
        assertThat(offer.getClosedAt()).isNotNull();
        assertThat(offer.getClosedBy()).isNull();
        verify(userRepository, never()).findByUsername(any());
        verify(offerRepository).save(offer);
    }

    @ParameterizedTest
    @EnumSource(value = OfferStatus.class, names = "AGUARDANDO_ENCERRAMENTO_SECRETARIO", mode = EnumSource.Mode.EXCLUDE)
    void encerrarOfertaForaDoStatusAguardandoSecretarioLancaExcecao(OfferStatus status) {
        offer.setStatus(status);
        givenOfferExists();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.closeOffer(OFFER_ID, SECRETARIO));

        assertThat(ex.getMessage()).isEqualTo("A oferta ainda não está aguardando encerramento do secretário.");
        assertThat(offer.getStatus()).isEqualTo(status);
        assertThat(offer.getClosedAt()).isNull();
        verify(offerRepository, never()).save(any());
    }

    @Test
    void encerrarOfertaComSecretarioInexistenteLancaExcecao() {
        offer.setStatus(OfferStatus.AGUARDANDO_ENCERRAMENTO_SECRETARIO);
        givenOfferExists();
        when(userRepository.findByUsername(SECRETARIO)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.closeOffer(OFFER_ID, SECRETARIO));

        assertThat(ex.getMessage()).isEqualTo("Secretário autenticado não encontrado.");
        verify(offerRepository, never()).save(any());
    }

    @Test
    void encerrarOfertaNaApiRetornaResumoDaOfertaConcluida() {
        offer.setStatus(OfferStatus.AGUARDANDO_ENCERRAMENTO_SECRETARIO);
        givenOfferExists();
        when(userRepository.findByUsername(SECRETARIO))
                .thenReturn(Optional.of(user(30L, SECRETARIO, UserRole.SECRETARIO)));
        when(offerRepository.save(offer)).thenReturn(offer);
        OfferSummaryResponse summary = mock(OfferSummaryResponse.class);
        when(offerApiMapper.toOfferSummary(offer)).thenReturn(summary);

        assertThat(service.closeOfferForApi(OFFER_ID, SECRETARIO)).isSameAs(summary);
        assertThat(offer.getStatus()).isEqualTo(OfferStatus.CONCLUIDA);
    }

    private void givenOfferExists() {
        when(offerRepository.findById(OFFER_ID)).thenReturn(Optional.of(offer));
    }

    private void givenProfessorAndCreator(User professor, User creator) {
        when(userRepository.findById(PROFESSOR_ID)).thenReturn(Optional.of(professor));
        when(userRepository.findByUsername(creator.getUsername())).thenReturn(Optional.of(creator));
        when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private void assertEnrolled(User student) {
        ArgumentCaptor<OfferStudent> captor = ArgumentCaptor.forClass(OfferStudent.class);
        verify(offerStudentRepository).save(captor.capture());
        assertThat(captor.getValue().getOffer()).isSameAs(offer);
        assertThat(captor.getValue().getStudent()).isSameAs(student);
    }

    private static OfferForm offerForm(String name) {
        OfferForm form = new OfferForm();
        form.setName(name);
        form.setSemester("2026/2");
        form.setStartDate(LocalDate.of(2026, 8, 1));
        form.setEndDate(LocalDate.of(2026, 12, 15));
        form.setResponsibleProfessorId(PROFESSOR_ID);
        return form;
    }

    private static StudentForm studentForm(String fullName, String email, String ra) {
        StudentForm form = new StudentForm();
        form.setFullName(fullName);
        form.setEmail(email);
        form.setRa(ra);
        return form;
    }

    private static MockMultipartFile csv(String content) {
        return new MockMultipartFile("file", "alunos.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));
    }

    private static OfferStudent enrollment(Long id, Offer offer) {
        OfferStudent enrollment = new OfferStudent();
        enrollment.setId(id);
        enrollment.setOffer(offer);
        return enrollment;
    }

    private static User professor() {
        return user(PROFESSOR_ID, "aendo", UserRole.PROFESSOR);
    }

    private static User user(Long id, String username, UserRole role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setFullName(username);
        user.setEmail(username + "@ufscar.br");
        user.setRole(role);
        return user;
    }
}
