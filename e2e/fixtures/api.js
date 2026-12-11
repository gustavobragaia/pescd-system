// Preparação de dados pela API, para os testes do aluno não dependerem
// das ofertas semeadas (todas já terminaram).
import { request } from '@playwright/test';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { USERS } from './users.js';

const API_URL = 'http://localhost:8082';

async function session(username, password = USERS[username]?.password) {
  const ctx = await request.newContext({ baseURL: API_URL });
  await ctx.get('/api/offers');
  const xsrf = async () => {
    const { cookies } = await ctx.storageState();
    return cookies.find((c) => c.name === 'XSRF-TOKEN')?.value;
  };
  const post = async (url, options = {}) => {
    const response = await ctx.post(url, {
      ...options,
      headers: { 'X-XSRF-TOKEN': await xsrf(), ...(options.headers || {}) },
    });
    if (!response.ok()) {
      throw new Error(`POST ${url} falhou: ${response.status()} ${await response.text()}`);
    }
    return response.status() === 204 ? null : response.json();
  };
  await post('/api/auth/login', { data: { username, password } });
  return { ctx, post, get: async (url) => (await ctx.get(url)).json() };
}

function isoDate(daysFromToday) {
  const date = new Date();
  date.setDate(date.getDate() + daysFromToday);
  return date.toISOString().slice(0, 10);
}

// Cria uma oferta em andamento com um aluno novo inscrito.
// O aluno entra com o e-mail como usuário e o RA como senha (S.02).
export async function createOfferWithNewStudent() {
  const id = Date.now();
  const secretary = await session('secretario');
  const professors = await secretary.get('/api/secretary/offers/professors');
  const responsible = professors.find((p) => p.username === 'aendo') ?? professors[0];

  const offer = await secretary.post('/api/secretary/offers', {
    data: {
      name: `Oferta E2E ${id}`,
      semester: '2026/2',
      startDate: isoDate(-7),
      endDate: isoDate(60),
      responsibleProfessorId: responsible.id,
    },
  });

  const student = { fullName: `Aluno E2E ${id}`, email: `aluno.e2e.${id}@estudante.ufscar.br`, ra: `${id}`.slice(-7) };
  const details = await secretary.post(`/api/secretary/offers/${offer.id}/students`, { data: student });
  await secretary.ctx.dispose();

  const enrolled = details.students.find((s) => s.student.email === student.email);
  return {
    offerId: offer.id,
    offerName: offer.name,
    semester: '2026/2',
    username: student.email,
    password: student.ra,
    studentUserId: enrolled.student.id,
  };
}

// Envia o plano pela API e aprova como supervisor, deixando o aluno em "Plano aprovado".
export async function approveWorkPlan(data, supervisor = 'alevada') {
  const professor = await session(supervisor);
  const supervisorUser = await professor.get('/api/auth/me');
  const student = await session(data.username, data.password);
  const [enrollment] = await student.get('/api/aluno/ofertas');
  await student.post(`/api/aluno/ofertas/${enrollment.enrollment.enrollmentId}/plano`, {
    multipart: {
      disciplineCode: '1001',
      disciplineName: 'Algoritmos e Estruturas de Dados',
      disciplineCourse: 'Ciência da Computação',
      supervisorId: String(supervisorUser.id),
      file: { name: 'plano.pdf', mimeType: 'application/pdf', buffer: readFileSync(PDF) },
    },
  });
  await student.ctx.dispose();

  await professor.post(`/api/professor/supervisor/offers/${data.offerId}/students/${data.studentUserId}/work-plan/approve`, {
    data: { parecer: 'Plano adequado.' },
  });
  await professor.ctx.dispose();
}

// fileURLToPath em vez de .pathname: no Windows o .pathname vira "/C:/..." e o arquivo não é encontrado.
export const PDF = fileURLToPath(new URL('./files/documento.pdf', import.meta.url));
export const NOT_PDF = fileURLToPath(new URL('./files/documento.txt', import.meta.url));
