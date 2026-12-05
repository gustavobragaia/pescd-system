// Dados das ofertas e alunos criados pelos testes do secretário. Cada teste
// cria a própria oferta, com um nome diferente, para não depender dos dados
// do DataInitializer nem de outros testes.

function daysFromToday(days) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  return date.toISOString().slice(0, 10);
}

export function newOffer() {
  return {
    name: `Oferta E2E ${Date.now()}`,
    semester: '2026/2',
    startDate: daysFromToday(-30),
    endDate: daysFromToday(60),
    professor: 'César Comin',
  };
}

export function newStudent() {
  const id = Date.now();
  return {
    fullName: `Aluno E2E ${id}`,
    email: `aluno${id}@estudante.ufscar.br`,
    ra: String(id).slice(-6),
  };
}
