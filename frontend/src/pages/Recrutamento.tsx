import { useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../lib/api';
import CrudLayout from '../components/CrudLayout';
import { useToast } from '../components/Toast';
import { PageLoading } from '../components/Layout';

type AnyObj = any;
const STATUS_VAGA = ['ABERTA', 'PAUSADA', 'FECHADA', 'CANCELADA'];
const STATUS_CANDIDATURA = ['TRIAGEM', 'ENTREVISTA', 'TESTE', 'OFERTA', 'ADMITIDO', 'REPROVADO', 'DESISTIU'];
const TIPOS_ENTREVISTA = ['RH', 'TECNICA', 'GESTOR', 'ONLINE', 'PRESENCIAL'];

type Tab = 'vagas' | 'candidatos' | 'candidaturas' | 'entrevistas';

export function Recrutamento() {
  const [tab, setTab] = useState<Tab>('vagas');
  return (
    <CrudLayout title="Recrutamento (ATS)">
      <div className="mb-4 flex flex-wrap gap-2">
        {([
          ['vagas', 'Vagas'],
          ['candidatos', 'Candidatos'],
          ['candidaturas', 'Candidaturas / Kanban'],
          ['entrevistas', 'Entrevistas'],
        ] as [Tab, string][]).map(([t, label]) => (
          <button key={t} onClick={() => setTab(t)}
            className={`px-3 py-2 rounded-lg text-sm ${tab === t ? 'bg-sky-600 text-white' : 'bg-slate-800 text-slate-300 hover:bg-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>
      {tab === 'vagas' && <VagasTab />}
      {tab === 'candidatos' && <CandidatosTab />}
      {tab === 'candidaturas' && <CandidaturasTab />}
      {tab === 'entrevistas' && <EntrevistasTab />}
    </CrudLayout>
  );
}

function Pager({ page, totalPages, onPage }: { page: number; totalPages: number; onPage: (p: number) => void }) {
  return (
    <div className="flex items-center gap-2 mt-3 text-sm text-slate-300">
      <button disabled={page <= 0} onClick={() => onPage(page - 1)} className="px-2 py-1 rounded bg-slate-800 disabled:opacity-40">Anterior</button>
      <span>Página {page + 1} de {Math.max(totalPages, 1)}</span>
      <button disabled={page + 1 >= totalPages} onClick={() => onPage(page + 1)} className="px-2 py-1 rounded bg-slate-800 disabled:opacity-40">Próxima</button>
    </div>
  );
}

function VagasTab() {
  const qc = useQueryClient();
  const { showToast } = useToast();
  const [editing, setEditing] = useState<AnyObj | null>(null);
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const [form, setForm] = useState<AnyObj>({ titulo: '', quantidadeVagas: 1, status: 'ABERTA', tipoContrato: 'CLT', modalidade: 'PRESENCIAL', localidade: '', descricao: '', requisitos: '' });
  const { data, isLoading } = useQuery({
    queryKey: ['vagas', q, page],
    queryFn: async () => (await api.get('/recrutamento/vagas/paginado', { params: { q: q || undefined, page, size: 10 } })).data,
  });
  const vagas = data?.content ?? [];
  const save = useMutation({
    mutationFn: async () => editing?.id
      ? api.put(`/recrutamento/vagas/${editing.id}`, { ...form, quantidadeVagas: Number(form.quantidadeVagas || 1) })
      : api.post('/recrutamento/vagas', { ...form, quantidadeVagas: Number(form.quantidadeVagas || 1) }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['vagas'] }); setEditing(null); setForm({ titulo: '', quantidadeVagas: 1, status: 'ABERTA', tipoContrato: 'CLT', modalidade: 'PRESENCIAL', localidade: '', descricao: '', requisitos: '' }); showToast('Vaga salva.', 'success'); },
    onError: () => showToast('Erro ao salvar vaga.', 'error'),
  });
  if (isLoading) return <PageLoading text="Carregando vagas..." />;
  return (
    <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
      <div className="xl:col-span-2 rounded-xl border border-slate-700 p-4">
        <input className="w-full mb-3 bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Buscar vaga..." value={q} onChange={e => { setQ(e.target.value); setPage(0); }} />
        <div className="overflow-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-800"><tr>
              <th className="px-3 py-2 text-slate-400">Título</th><th className="px-3 py-2 text-slate-400">Status</th><th className="px-3 py-2 text-slate-400">Vagas</th><th className="px-3 py-2 text-slate-400">Local</th><th className="px-3 py-2">Ação</th>
            </tr></thead>
            <tbody>
              {vagas.map((v: AnyObj) => (
                <tr key={v.id} className="border-t border-slate-700">
                  <td className="px-3 py-2 text-white">{v.titulo}</td>
                  <td className="px-3 py-2 text-slate-300">{v.status}</td>
                  <td className="px-3 py-2 text-slate-300">{v.quantidadeVagas ?? '-'}</td>
                  <td className="px-3 py-2 text-slate-300">{v.localidade ?? '-'}</td>
                  <td className="px-3 py-2"><button className="text-sky-400 hover:text-sky-300" onClick={() => { setEditing(v); setForm({ ...v }); }}>Editar</button></td>
                </tr>
              ))}
              {vagas.length === 0 && <tr><td className="px-3 py-4 text-slate-500" colSpan={5}>Nenhuma vaga encontrada.</td></tr>}
            </tbody>
          </table>
        </div>
        <Pager page={data?.page ?? 0} totalPages={data?.totalPages ?? 0} onPage={setPage} />
      </div>
      <div className="rounded-xl border border-slate-700 p-4">
        <h3 className="text-white font-medium mb-3">{editing ? 'Editar vaga' : 'Nova vaga'}</h3>
        <div className="space-y-2">
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Título" value={form.titulo || ''} onChange={e => setForm({ ...form, titulo: e.target.value })} />
          <div className="grid grid-cols-2 gap-2">
            <input type="number" className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Qtd" value={form.quantidadeVagas || 1} onChange={e => setForm({ ...form, quantidadeVagas: e.target.value })} />
            <select className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" value={form.status || 'ABERTA'} onChange={e => setForm({ ...form, status: e.target.value })}>{STATUS_VAGA.map(s => <option key={s} value={s}>{s}</option>)}</select>
          </div>
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Localidade" value={form.localidade || ''} onChange={e => setForm({ ...form, localidade: e.target.value })} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Tipo contrato (CLT/PJ...)" value={form.tipoContrato || ''} onChange={e => setForm({ ...form, tipoContrato: e.target.value })} />
          <textarea className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Descrição" value={form.descricao || ''} onChange={e => setForm({ ...form, descricao: e.target.value })} />
          <div className="flex gap-2">
            <button onClick={() => save.mutate()} disabled={!form.titulo || save.isPending} className="px-3 py-2 rounded bg-sky-600 text-white disabled:opacity-50">{save.isPending ? 'Salvando...' : 'Salvar'}</button>
            {editing && <button onClick={() => { setEditing(null); setForm({ titulo: '', quantidadeVagas: 1, status: 'ABERTA', tipoContrato: 'CLT', modalidade: 'PRESENCIAL', localidade: '', descricao: '', requisitos: '' }); }} className="px-3 py-2 rounded bg-slate-700 text-slate-200">Cancelar</button>}
          </div>
        </div>
      </div>
    </div>
  );
}

function CandidatosTab() {
  const qc = useQueryClient();
  const { showToast } = useToast();
  const [editing, setEditing] = useState<AnyObj | null>(null);
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const [consentTarget, setConsentTarget] = useState<AnyObj | null>(null);
  const [consentForm, setConsentForm] = useState({ consentimentoLgpd: true, origem: 'PORTAL_RH', versao: 'v1' });
  const [form, setForm] = useState<AnyObj>({ nome: '', email: '', telefone: '', cpf: '', cidade: '', estado: '', fonte: '', bancoTalentos: false, observacoes: '' });
  const { data, isLoading } = useQuery({
    queryKey: ['candidatos', q, page],
    queryFn: async () => (await api.get('/recrutamento/candidatos/paginado', { params: { q: q || undefined, page, size: 10 } })).data,
  });
  const candidatos = data?.content ?? [];
  const save = useMutation({
    mutationFn: async () => editing?.id ? api.put(`/recrutamento/candidatos/${editing.id}`, form) : api.post('/recrutamento/candidatos', form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidatos'] }); setEditing(null); setForm({ nome: '', email: '', telefone: '', cpf: '', cidade: '', estado: '', fonte: '', bancoTalentos: false, observacoes: '' }); showToast('Candidato salvo.', 'success'); },
    onError: () => showToast('Erro ao salvar candidato.', 'error'),
  });
  const toggleBanco = useMutation({
    mutationFn: async (c: AnyObj) => api.patch(`/recrutamento/candidatos/${c.id}/banco-talentos`, null, { params: { ativo: !c.bancoTalentos } }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidatos'] }); showToast('Banco de talentos atualizado.', 'success'); },
    onError: () => showToast('Erro ao atualizar banco de talentos.', 'error'),
  });
  const registrarConsent = useMutation({
    mutationFn: async () => api.post(`/recrutamento/candidatos/${consentTarget.id}/consentimento`, consentForm),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidatos'] }); setConsentTarget(null); showToast('Consentimento registrado.', 'success'); },
    onError: () => showToast('Erro ao registrar consentimento.', 'error'),
  });
  const anonimizar = useMutation({
    mutationFn: async (c: AnyObj) => {
      const motivo = window.prompt('Motivo da anonimização LGPD (opcional):', 'Solicitação do titular') || undefined;
      return api.post(`/recrutamento/candidatos/${c.id}/anonimizar`, null, { params: { motivo } });
    },
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidatos'] }); showToast('Candidato anonimizado.', 'success'); },
    onError: () => showToast('Erro ao anonimizar candidato.', 'error'),
  });
  const exportCsv = async () => {
    try {
      const res = await api.get('/recrutamento/candidatos/export/csv', { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data], { type: 'text/csv;charset=utf-8;' }));
      const a = document.createElement('a');
      a.href = url; a.download = 'candidatos.csv'; a.click();
      window.URL.revokeObjectURL(url);
    } catch { showToast('Erro ao exportar CSV.', 'error'); }
  };

  if (isLoading) return <PageLoading text="Carregando candidatos..." />;
  return (
    <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
      <div className="xl:col-span-2 rounded-xl border border-slate-700 p-4">
        <div className="flex gap-2 mb-3">
          <input className="flex-1 bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Buscar candidato..." value={q} onChange={e => { setQ(e.target.value); setPage(0); }} />
          <button onClick={exportCsv} className="px-3 py-2 rounded bg-emerald-700 text-white text-sm">Exportar CSV</button>
        </div>
        <div className="overflow-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-800"><tr>
              <th className="px-3 py-2 text-slate-400">Nome</th><th className="px-3 py-2 text-slate-400">Contato</th><th className="px-3 py-2 text-slate-400">LGPD</th><th className="px-3 py-2">Ações</th>
            </tr></thead>
            <tbody>
              {candidatos.map((c: AnyObj) => (
                <tr key={c.id} className="border-t border-slate-700 align-top">
                  <td className="px-3 py-2 text-white">
                    <div>{c.nome}</div>
                    <div className="text-xs text-slate-500">{c.bancoTalentos ? 'Banco de talentos' : ''}{c.anonimizadoEm ? ' • Anonimizado' : ''}</div>
                  </td>
                  <td className="px-3 py-2 text-slate-300">{c.email || c.telefone || '-'}</td>
                  <td className="px-3 py-2 text-slate-300">
                    <div>{c.consentimentoLgpd ? 'Consentido' : 'Sem consentimento'}</div>
                    <div className="text-xs text-slate-500">{c.consentimentoEm ? String(c.consentimentoEm).replace('T', ' ') : ''}</div>
                  </td>
                  <td className="px-3 py-2">
                    <div className="flex flex-wrap gap-2">
                      <button className="text-sky-400" onClick={() => { setEditing(c); setForm({ ...c }); }}>Editar</button>
                      <button className="text-amber-400" onClick={() => toggleBanco.mutate(c)}>{c.bancoTalentos ? 'Remover banco' : 'Banco'}</button>
                      <button className="text-emerald-400" onClick={() => { setConsentTarget(c); setConsentForm({ consentimentoLgpd: !c.consentimentoLgpd ? true : true, origem: c.consentimentoOrigem || 'PORTAL_RH', versao: c.consentimentoVersao || 'v1' }); }}>Consentimento</button>
                      <button className="text-rose-400" disabled={!!c.anonimizadoEm} onClick={() => { if (window.confirm('Anonimizar candidato (LGPD)? Esta ação remove PII.')) anonimizar.mutate(c); }}>Anonimizar</button>
                    </div>
                  </td>
                </tr>
              ))}
              {candidatos.length === 0 && <tr><td className="px-3 py-4 text-slate-500" colSpan={4}>Nenhum candidato encontrado.</td></tr>}
            </tbody>
          </table>
        </div>
        <Pager page={data?.page ?? 0} totalPages={data?.totalPages ?? 0} onPage={setPage} />
      </div>
      <div className="rounded-xl border border-slate-700 p-4">
        <h3 className="text-white font-medium mb-3">{editing ? 'Editar candidato' : 'Novo candidato'}</h3>
        <div className="space-y-2">
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Nome" value={form.nome || ''} onChange={e => setForm({ ...form, nome: e.target.value })} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Email" value={form.email || ''} onChange={e => setForm({ ...form, email: e.target.value })} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Telefone" value={form.telefone || ''} onChange={e => setForm({ ...form, telefone: e.target.value })} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="CPF" value={form.cpf || ''} onChange={e => setForm({ ...form, cpf: e.target.value })} />
          <div className="grid grid-cols-2 gap-2">
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Cidade" value={form.cidade || ''} onChange={e => setForm({ ...form, cidade: e.target.value })} />
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="UF" value={form.estado || ''} onChange={e => setForm({ ...form, estado: e.target.value })} />
          </div>
          <label className="flex items-center gap-2 text-sm text-slate-300"><input type="checkbox" checked={!!form.bancoTalentos} onChange={e => setForm({ ...form, bancoTalentos: e.target.checked })} /> Banco de talentos</label>
          <div className="flex gap-2">
            <button onClick={() => save.mutate()} disabled={!form.nome || save.isPending} className="px-3 py-2 rounded bg-sky-600 text-white disabled:opacity-50">{save.isPending ? 'Salvando...' : 'Salvar'}</button>
            {editing && <button onClick={() => { setEditing(null); setForm({ nome: '', email: '', telefone: '', cpf: '', cidade: '', estado: '', fonte: '', bancoTalentos: false, observacoes: '' }); }} className="px-3 py-2 rounded bg-slate-700 text-slate-200">Cancelar</button>}
          </div>
        </div>

        {consentTarget && (
          <div className="mt-4 border-t border-slate-700 pt-3 space-y-2">
            <h4 className="text-sm font-medium text-white">Consentimento LGPD — {consentTarget.nome}</h4>
            <label className="flex items-center gap-2 text-sm text-slate-300"><input type="checkbox" checked={consentForm.consentimentoLgpd} onChange={e => setConsentForm({ ...consentForm, consentimentoLgpd: e.target.checked })} /> Consentimento concedido</label>
            <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Origem (ex: PORTAL_RH)" value={consentForm.origem} onChange={e => setConsentForm({ ...consentForm, origem: e.target.value })} />
            <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Versão (ex: v1)" value={consentForm.versao} onChange={e => setConsentForm({ ...consentForm, versao: e.target.value })} />
            <div className="flex gap-2">
              <button onClick={() => registrarConsent.mutate()} disabled={registrarConsent.isPending} className="px-3 py-2 rounded bg-emerald-700 text-white disabled:opacity-50">Registrar</button>
              <button onClick={() => setConsentTarget(null)} className="px-3 py-2 rounded bg-slate-700 text-slate-200">Fechar</button>
            </div>
                        <div className="text-xs text-slate-400">
              <label className="block mb-1">Evidencia de consentimento (arquivo)</label>
              <input type="file" className="block w-full text-xs text-slate-300" onChange={(e) => {
                const f = e.target.files?.[0];
                if (!f || !consentTarget) return;
                const fd = new FormData();
                fd.append('arquivo', f);
                api.post(`/recrutamento/candidatos/${consentTarget.id}/consentimento/evidencia`, fd, { headers: { 'Content-Type': 'multipart/form-data' } })
                  .then(() => { showToast('Evidencia de consentimento enviada.', 'success'); qc.invalidateQueries({ queryKey: ['candidatos'] }); })
                  .catch(() => showToast('Erro ao enviar evidencia.', 'error'))
                  .finally(() => { e.target.value = ''; });
              }} />
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

function CandidaturasTab() {
  const qc = useQueryClient();
  const { showToast } = useToast();
  const [vagaId, setVagaId] = useState('');
  const [candidatoId, setCandidatoId] = useState('');
  const [page, setPage] = useState(0);
  const [q, setQ] = useState('');
  const [admitTarget, setAdmitTarget] = useState<AnyObj | null>(null);
  const [admitForm, setAdmitForm] = useState<AnyObj>({ nome: '', cpf: '', email: '', telefone: '', dataNascimento: '', dataAdmissao: '', salarioBase: '' });

  const { data: vagasData } = useQuery({ queryKey: ['vagas-all'], queryFn: async () => (await api.get('/recrutamento/vagas')).data });
  const { data: candData } = useQuery({ queryKey: ['candidatos-all'], queryFn: async () => (await api.get('/recrutamento/candidatos')).data });
  const vagas = vagasData ?? [];
  const candidatos = candData ?? [];

  const { data: paged, isLoading } = useQuery({
    queryKey: ['candidaturas', vagaId, q, page],
    queryFn: async () => (await api.get('/recrutamento/candidaturas/paginado', { params: { vagaId: vagaId || undefined, q: q || undefined, page, size: 20 } })).data,
  });
  const candidaturas = paged?.content ?? [];

  const { data: kanbanData } = useQuery({
    queryKey: ['kanban', vagaId],
    queryFn: async () => (await api.get('/recrutamento/candidaturas/kanban', { params: { vagaId } })).data,
    enabled: !!vagaId,
  });

  const criar = useMutation({
    mutationFn: async () => api.post('/recrutamento/candidaturas', { vagaId, candidatoId, origem: 'MANUAL' }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidaturas'] }); qc.invalidateQueries({ queryKey: ['kanban'] }); showToast('Candidatura criada.', 'success'); },
    onError: () => showToast('Erro ao criar candidatura.', 'error'),
  });
  const mover = useMutation({
    mutationFn: async ({ id, status }: { id: string; status: string }) => api.patch(`/recrutamento/candidaturas/${id}/mover`, { status }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidaturas'] }); qc.invalidateQueries({ queryKey: ['kanban'] }); },
    onError: () => showToast('Erro ao mover candidatura.', 'error'),
  });
  const aprovar = useMutation({
    mutationFn: async (c: AnyObj) => api.post(`/recrutamento/candidaturas/${c.id}/aprovar`),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidaturas'] }); qc.invalidateQueries({ queryKey: ['kanban'] }); showToast('Candidatura aprovada.', 'success'); },
    onError: () => showToast('Erro ao aprovar.', 'error'),
  });
  const admitir = useMutation({
    mutationFn: async () => {
      const payload = {
        funcionario: {
          nome: admitForm.nome,
          cpf: admitForm.cpf,
          email: admitForm.email || undefined,
          telefone: admitForm.telefone || undefined,
          dataNascimento: admitForm.dataNascimento,
          dataAdmissao: admitForm.dataAdmissao || undefined,
          salarioBase: admitForm.salarioBase ? Number(admitForm.salarioBase) : undefined,
        },
        marcarBancoTalentos: false,
      };
      return api.post(`/recrutamento/candidaturas/${admitTarget.id}/admitir`, payload);
    },
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['candidaturas'] }); qc.invalidateQueries({ queryKey: ['kanban'] }); setAdmitTarget(null); showToast('Candidato admitido (fluxo assistido).', 'success'); },
    onError: () => showToast('Erro ao admitir. Verifique campos obrigatórios (nome, CPF, nascimento).', 'error'),
  });

  const colunas = useMemo(() => STATUS_CANDIDATURA.map(status => ({
    status,
    items: (vagaId && kanbanData ? (kanbanData[status] || []) : (candidaturas as AnyObj[]).filter(c => c.status === status)) as AnyObj[],
  })), [candidaturas, kanbanData, vagaId]);

  const openAdmit = (c: AnyObj) => {
    const cand = candidatos.find((x: AnyObj) => x.id === c.candidatoId);
    setAdmitTarget(c);
    setAdmitForm({
      nome: cand?.nome || c.candidatoNome || '',
      cpf: cand?.cpf || '',
      email: cand?.email || '',
      telefone: cand?.telefone || '',
      dataNascimento: '',
      dataAdmissao: new Date().toISOString().slice(0, 10),
      salarioBase: '',
    });
  };

  return (
    <div className="space-y-4">
      <div className="rounded-xl border border-slate-700 p-4 flex flex-wrap gap-2 items-end">
        <div>
          <label className="block text-xs text-slate-400 mb-1">Vaga</label>
          <select className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white min-w-[220px]" value={vagaId} onChange={e => { setVagaId(e.target.value); setPage(0); }}>
            <option value="">Todas</option>
            {vagas.map((v: AnyObj) => <option key={v.id} value={v.id}>{v.titulo}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">Candidato</label>
          <select className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white min-w-[220px]" value={candidatoId} onChange={e => setCandidatoId(e.target.value)}>
            <option value="">Selecione...</option>
            {candidatos.map((c: AnyObj) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </div>
        <button disabled={!vagaId || !candidatoId || criar.isPending} onClick={() => criar.mutate()} className="px-3 py-2 rounded bg-sky-600 text-white disabled:opacity-50">Vincular candidatura</button>
        <div className="flex-1" />
        <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Buscar candidatura..." value={q} onChange={e => { setQ(e.target.value); setPage(0); }} />
      </div>

      {isLoading ? <PageLoading text="Carregando candidaturas..." /> : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-3">
            {colunas.map(col => (
              <div key={col.status} className="rounded-xl border border-slate-700 bg-slate-900/40 p-3 min-h-[140px]">
                <div className="flex items-center justify-between mb-2">
                  <h4 className="text-sm font-medium text-slate-200">{col.status}</h4>
                  <span className="text-xs text-slate-500">{col.items.length}</span>
                </div>
                <div className="space-y-2">
                  {col.items.map((c: AnyObj) => (
                    <div key={c.id} className="rounded-lg border border-slate-700 bg-slate-800 p-2">
                      <div className="text-sm text-white">{c.candidatoNome || c.candidatoId}</div>
                      <div className="text-xs text-slate-400 mb-2">{c.vagaTitulo || c.vagaId}</div>
                      <select className="w-full bg-slate-900 border border-slate-700 rounded px-2 py-1 text-xs text-slate-200 mb-2" value={c.status} onChange={e => mover.mutate({ id: c.id, status: e.target.value })}>
                        {STATUS_CANDIDATURA.map(s => <option key={s} value={s}>{s}</option>)}
                      </select>
                      <div className="flex gap-2 flex-wrap">
                        <button onClick={() => aprovar.mutate(c)} className="text-xs text-emerald-400 hover:text-emerald-300">Aprovar</button>
                        <button onClick={() => openAdmit(c)} className="text-xs text-sky-400 hover:text-sky-300">Admitir</button>
                      </div>
                    </div>
                  ))}
                  {col.items.length === 0 && <div className="text-xs text-slate-500">Sem candidaturas</div>}
                </div>
              </div>
            ))}
          </div>
          {!vagaId && <Pager page={paged?.page ?? 0} totalPages={paged?.totalPages ?? 0} onPage={setPage} />}
        </>
      )}

      {admitTarget && (
        <div className="rounded-xl border border-slate-700 p-4">
          <h3 className="text-white font-medium mb-3">Admissão assistida — {admitTarget.candidatoNome}</h3>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-2">
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Nome *" value={admitForm.nome} onChange={e => setAdmitForm({ ...admitForm, nome: e.target.value })} />
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="CPF *" value={admitForm.cpf} onChange={e => setAdmitForm({ ...admitForm, cpf: e.target.value })} />
            <input type="date" className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Nascimento *" value={admitForm.dataNascimento} onChange={e => setAdmitForm({ ...admitForm, dataNascimento: e.target.value })} />
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Email" value={admitForm.email} onChange={e => setAdmitForm({ ...admitForm, email: e.target.value })} />
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Telefone" value={admitForm.telefone} onChange={e => setAdmitForm({ ...admitForm, telefone: e.target.value })} />
            <input type="date" className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Data admissão" value={admitForm.dataAdmissao} onChange={e => setAdmitForm({ ...admitForm, dataAdmissao: e.target.value })} />
            <input type="number" className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Salário base" value={admitForm.salarioBase} onChange={e => setAdmitForm({ ...admitForm, salarioBase: e.target.value })} />
          </div>
          <p className="text-xs text-slate-500 mt-2">Campos mínimos para admissão assistida. Complete o cadastro do funcionário depois em Admissão/Funcionários se necessário.</p>
          <div className="flex gap-2 mt-3">
            <button onClick={() => admitir.mutate()} disabled={admitir.isPending || !admitForm.nome || !admitForm.cpf || !admitForm.dataNascimento} className="px-3 py-2 rounded bg-emerald-700 text-white disabled:opacity-50">{admitir.isPending ? 'Admitindo...' : 'Confirmar admissão'}</button>
            <button onClick={() => setAdmitTarget(null)} className="px-3 py-2 rounded bg-slate-700 text-slate-200">Cancelar</button>
          </div>
        </div>
      )}
    </div>
  );
}

function EntrevistasTab() {
  const qc = useQueryClient();
  const { showToast } = useToast();
  const [candidaturaId, setCandidaturaId] = useState('');
  const [form, setForm] = useState<AnyObj>({ candidaturaId: '', dataHora: '', tipo: 'RH', local: '', feedback: '' });
  const { data: candidaturas = [] } = useQuery({ queryKey: ['candidaturas-all'], queryFn: async () => (await api.get('/recrutamento/candidaturas')).data });
  const { data: entrevistas = [], isLoading } = useQuery({
    queryKey: ['entrevistas', candidaturaId],
    queryFn: async () => (await api.get('/recrutamento/entrevistas', { params: candidaturaId ? { candidaturaId } : {} })).data,
  });
  const agendar = useMutation({
    mutationFn: async () => api.post('/recrutamento/entrevistas', {
      candidaturaId: form.candidaturaId,
      dataHora: form.dataHora ? new Date(form.dataHora).toISOString() : null,
      tipo: form.tipo || null,
      local: form.local || null,
      feedback: form.feedback || null,
    }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['entrevistas'] }); setForm({ candidaturaId: form.candidaturaId, dataHora: '', tipo: 'RH', local: '', feedback: '' }); showToast('Entrevista agendada.', 'success'); },
    onError: () => showToast('Erro ao agendar entrevista.', 'error'),
  });

  return (
    <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
      <div className="xl:col-span-2 rounded-xl border border-slate-700 p-4">
        <div className="flex gap-2 mb-3 items-end">
          <div>
            <label className="block text-xs text-slate-400 mb-1">Filtrar por candidatura</label>
            <select className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white min-w-[260px]" value={candidaturaId} onChange={e => setCandidaturaId(e.target.value)}>
              <option value="">Todas</option>
              {candidaturas.map((c: AnyObj) => <option key={c.id} value={c.id}>{c.candidatoNome} — {c.vagaTitulo} ({c.status})</option>)}
            </select>
          </div>
        </div>
        {isLoading ? <PageLoading text="Carregando entrevistas..." /> : (
          <div className="overflow-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-800"><tr>
                <th className="px-3 py-2 text-slate-400">Data/hora</th><th className="px-3 py-2 text-slate-400">Candidatura</th><th className="px-3 py-2 text-slate-400">Tipo</th><th className="px-3 py-2 text-slate-400">Local</th><th className="px-3 py-2 text-slate-400">Feedback</th>
              </tr></thead>
              <tbody>
                {(entrevistas as AnyObj[]).map((e: AnyObj) => (
                  <tr key={e.id} className="border-t border-slate-700">
                    <td className="px-3 py-2 text-slate-300">{e.dataHora ? String(e.dataHora).replace('T', ' ').slice(0, 16) : '-'}</td>
                    <td className="px-3 py-2 text-white">{e.candidaturaId}</td>
                    <td className="px-3 py-2 text-slate-300">{e.tipo || '-'}</td>
                    <td className="px-3 py-2 text-slate-300">{e.local || '-'}</td>
                    <td className="px-3 py-2 text-slate-300">{e.feedback || '-'}</td>
                  </tr>
                ))}
                {(entrevistas as AnyObj[]).length === 0 && <tr><td className="px-3 py-4 text-slate-500" colSpan={5}>Nenhuma entrevista.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
      <div className="rounded-xl border border-slate-700 p-4">
        <h3 className="text-white font-medium mb-3">Agendar entrevista</h3>
        <div className="space-y-2">
          <select className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" value={form.candidaturaId} onChange={e => setForm({ ...form, candidaturaId: e.target.value })}>
            <option value="">Selecione a candidatura...</option>
            {candidaturas.map((c: AnyObj) => <option key={c.id} value={c.id}>{c.candidatoNome} — {c.vagaTitulo}</option>)}
          </select>
          <input type="datetime-local" className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" value={form.dataHora} onChange={e => setForm({ ...form, dataHora: e.target.value })} />
          <select className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" value={form.tipo} onChange={e => setForm({ ...form, tipo: e.target.value })}>{TIPOS_ENTREVISTA.map(t => <option key={t} value={t}>{t}</option>)}</select>
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Local / link" value={form.local} onChange={e => setForm({ ...form, local: e.target.value })} />
          <textarea className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Feedback / observações" value={form.feedback} onChange={e => setForm({ ...form, feedback: e.target.value })} />
          <button onClick={() => agendar.mutate()} disabled={!form.candidaturaId || !form.dataHora || agendar.isPending} className="px-3 py-2 rounded bg-sky-600 text-white disabled:opacity-50">{agendar.isPending ? 'Agendando...' : 'Agendar'}</button>
        </div>
      </div>
    </div>
  );
}
