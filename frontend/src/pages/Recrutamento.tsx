import { useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../lib/api';
import CrudLayout from '../components/CrudLayout';
import { useToast } from '../components/Toast';
import { SearchBar, useSearchAndPagination } from '../components/SearchPagination';
import { PageLoading } from '../components/Layout';

type Vaga = any;
type Candidato = any;
type Candidatura = any;

const STATUS_VAGA = ['ABERTA','PAUSADA','FECHADA','CANCELADA'];
const STATUS_CANDIDATURA = ['TRIAGEM','ENTREVISTA','TESTE','OFERTA','ADMITIDO','REPROVADO','DESISTIU'];

export function Recrutamento() {
  const [tab, setTab] = useState<'vagas'|'candidatos'|'candidaturas'>('vagas');
  return (
    <CrudLayout title="Recrutamento (ATS)">
      <div className="mb-4 flex gap-2">
        {(['vagas','candidatos','candidaturas'] as const).map(t => (
          <button key={t} onClick={() => setTab(t)}
            className={`px-3 py-2 rounded-lg text-sm ${tab===t ? 'bg-sky-600 text-white' : 'bg-slate-800 text-slate-300 hover:bg-slate-700'}`}>
            {t === 'vagas' ? 'Vagas' : t === 'candidatos' ? 'Candidatos' : 'Candidaturas / Kanban'}
          </button>
        ))}
      </div>
      {tab === 'vagas' && <VagasTab />}
      {tab === 'candidatos' && <CandidatosTab />}
      {tab === 'candidaturas' && <CandidaturasTab />}
    </CrudLayout>
  );
}

function VagasTab() {
  const qc = useQueryClient();
  const { showToast } = useToast();
  const [editing, setEditing] = useState<Vaga|null>(null);
  const [form, setForm] = useState<any>({ titulo:'', quantidadeVagas:1, status:'ABERTA', tipoContrato:'CLT', modalidade:'PRESENCIAL', localidade:'', descricao:'', requisitos:'' });
  const { data: vagas = [], isLoading } = useQuery({ queryKey:['vagas'], queryFn: async () => (await api.get('/recrutamento/vagas')).data });
  const sp = useSearchAndPagination(vagas, ['titulo','status','tipoContrato','localidade'], 10);
  const save = useMutation({
    mutationFn: async () => editing?.id
      ? api.put(`/recrutamento/vagas/${editing.id}`, { ...form, quantidadeVagas: Number(form.quantidadeVagas||1) })
      : api.post('/recrutamento/vagas', { ...form, quantidadeVagas: Number(form.quantidadeVagas||1) }),
    onSuccess: () => { qc.invalidateQueries({queryKey:['vagas']}); setEditing(null); setForm({ titulo:'', quantidadeVagas:1, status:'ABERTA', tipoContrato:'CLT', modalidade:'PRESENCIAL', localidade:'', descricao:'', requisitos:'' }); showToast('Vaga salva.','success'); },
    onError: () => showToast('Erro ao salvar vaga.','error')
  });
  if (isLoading) return <PageLoading text="Carregando vagas..." />;
  return (
    <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
      <div className="xl:col-span-2 rounded-xl border border-slate-700 p-4">
        <SearchBar value={sp.search} onChange={sp.setSearch} placeholder="Buscar vaga..." />
        <div className="overflow-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-800"><tr>
              <th className="px-3 py-2 text-slate-400">Título</th><th className="px-3 py-2 text-slate-400">Status</th><th className="px-3 py-2 text-slate-400">Vagas</th><th className="px-3 py-2 text-slate-400">Local</th><th className="px-3 py-2">Ação</th>
            </tr></thead>
            <tbody>
              {sp.paginated.map((v: Vaga) => (
                <tr key={v.id} className="border-t border-slate-700">
                  <td className="px-3 py-2 text-white">{v.titulo}</td>
                  <td className="px-3 py-2 text-slate-300">{v.status}</td>
                  <td className="px-3 py-2 text-slate-300">{v.quantidadeVagas ?? '-'}</td>
                  <td className="px-3 py-2 text-slate-300">{v.localidade ?? '-'}</td>
                  <td className="px-3 py-2"><button className="text-sky-400 hover:text-sky-300" onClick={() => { setEditing(v); setForm({ ...v }); }}>Editar</button></td>
                </tr>
              ))}
              {sp.paginated.length === 0 && <tr><td className="px-3 py-4 text-slate-500" colSpan={5}>Nenhuma vaga encontrada.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
      <div className="rounded-xl border border-slate-700 p-4">
        <h3 className="text-white font-medium mb-3">{editing ? 'Editar vaga' : 'Nova vaga'}</h3>
        <div className="space-y-2">
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Título" value={form.titulo||''} onChange={e=>setForm({...form,titulo:e.target.value})} />
          <div className="grid grid-cols-2 gap-2">
            <input type="number" className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Qtd" value={form.quantidadeVagas||1} onChange={e=>setForm({...form,quantidadeVagas:e.target.value})} />
            <select className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" value={form.status||'ABERTA'} onChange={e=>setForm({...form,status:e.target.value})}>{STATUS_VAGA.map(s=><option key={s} value={s}>{s}</option>)}</select>
          </div>
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Localidade" value={form.localidade||''} onChange={e=>setForm({...form,localidade:e.target.value})} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Tipo contrato (CLT/PJ...)" value={form.tipoContrato||''} onChange={e=>setForm({...form,tipoContrato:e.target.value})} />
          <textarea className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Descrição" value={form.descricao||''} onChange={e=>setForm({...form,descricao:e.target.value})} />
          <div className="flex gap-2">
            <button onClick={()=>save.mutate()} disabled={!form.titulo || save.isPending} className="px-3 py-2 rounded bg-sky-600 text-white disabled:opacity-50">{save.isPending ? 'Salvando...' : 'Salvar'}</button>
            {editing && <button onClick={()=>{setEditing(null); setForm({ titulo:'', quantidadeVagas:1, status:'ABERTA', tipoContrato:'CLT', modalidade:'PRESENCIAL', localidade:'', descricao:'', requisitos:'' });}} className="px-3 py-2 rounded bg-slate-700 text-slate-200">Cancelar</button>}
          </div>
        </div>
      </div>
    </div>
  );
}

function CandidatosTab() {
  const qc = useQueryClient();
  const { showToast } = useToast();
  const [editing, setEditing] = useState<Candidato|null>(null);
  const [form, setForm] = useState<any>({ nome:'', email:'', telefone:'', cpf:'', cidade:'', estado:'', fonte:'', bancoTalentos:false, observacoes:'' });
  const { data: candidatos = [], isLoading } = useQuery({ queryKey:['candidatos'], queryFn: async () => (await api.get('/recrutamento/candidatos')).data });
  const sp = useSearchAndPagination(candidatos, ['nome','email','telefone','cidade'], 10);
  const save = useMutation({
    mutationFn: async () => editing?.id ? api.put(`/recrutamento/candidatos/${editing.id}`, form) : api.post('/recrutamento/candidatos', form),
    onSuccess: () => { qc.invalidateQueries({queryKey:['candidatos']}); setEditing(null); setForm({ nome:'', email:'', telefone:'', cpf:'', cidade:'', estado:'', fonte:'', bancoTalentos:false, observacoes:'' }); showToast('Candidato salvo.','success'); },
    onError: () => showToast('Erro ao salvar candidato.','error')
  });
  const toggleBanco = useMutation({
    mutationFn: async (c: Candidato) => api.patch(`/recrutamento/candidatos/${c.id}/banco-talentos`, { bancoTalentos: !c.bancoTalentos }),
    onSuccess: () => { qc.invalidateQueries({queryKey:['candidatos']}); showToast('Banco de talentos atualizado.','success'); }
  });
  if (isLoading) return <PageLoading text="Carregando candidatos..." />;
  return (
    <div className="grid grid-cols-1 xl:grid-cols-3 gap-4">
      <div className="xl:col-span-2 rounded-xl border border-slate-700 p-4">
        <SearchBar value={sp.search} onChange={sp.setSearch} placeholder="Buscar candidato..." />
        <div className="overflow-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-800"><tr>
              <th className="px-3 py-2 text-slate-400">Nome</th><th className="px-3 py-2 text-slate-400">Contato</th><th className="px-3 py-2 text-slate-400">Banco</th><th className="px-3 py-2">Ações</th>
            </tr></thead>
            <tbody>
              {sp.paginated.map((c: Candidato) => (
                <tr key={c.id} className="border-t border-slate-700">
                  <td className="px-3 py-2 text-white">{c.nome}</td>
                  <td className="px-3 py-2 text-slate-300">{c.email || c.telefone || '-'}</td>
                  <td className="px-3 py-2 text-slate-300">{c.bancoTalentos ? 'Sim' : 'Não'}</td>
                  <td className="px-3 py-2 flex gap-3">
                    <button className="text-sky-400" onClick={() => { setEditing(c); setForm({ ...c }); }}>Editar</button>
                    <button className="text-amber-400" onClick={() => toggleBanco.mutate(c)}>{c.bancoTalentos ? 'Remover banco' : 'Banco talentos'}</button>
                  </td>
                </tr>
              ))}
              {sp.paginated.length === 0 && <tr><td className="px-3 py-4 text-slate-500" colSpan={4}>Nenhum candidato encontrado.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
      <div className="rounded-xl border border-slate-700 p-4">
        <h3 className="text-white font-medium mb-3">{editing ? 'Editar candidato' : 'Novo candidato'}</h3>
        <div className="space-y-2">
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Nome" value={form.nome||''} onChange={e=>setForm({...form,nome:e.target.value})} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Email" value={form.email||''} onChange={e=>setForm({...form,email:e.target.value})} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Telefone" value={form.telefone||''} onChange={e=>setForm({...form,telefone:e.target.value})} />
          <input className="w-full bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="CPF" value={form.cpf||''} onChange={e=>setForm({...form,cpf:e.target.value})} />
          <div className="grid grid-cols-2 gap-2">
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="Cidade" value={form.cidade||''} onChange={e=>setForm({...form,cidade:e.target.value})} />
            <input className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white" placeholder="UF" value={form.estado||''} onChange={e=>setForm({...form,estado:e.target.value})} />
          </div>
          <label className="flex items-center gap-2 text-sm text-slate-300"><input type="checkbox" checked={!!form.bancoTalentos} onChange={e=>setForm({...form,bancoTalentos:e.target.checked})} /> Banco de talentos</label>
          <div className="flex gap-2">
            <button onClick={()=>save.mutate()} disabled={!form.nome || save.isPending} className="px-3 py-2 rounded bg-sky-600 text-white disabled:opacity-50">{save.isPending ? 'Salvando...' : 'Salvar'}</button>
            {editing && <button onClick={()=>{setEditing(null); setForm({ nome:'', email:'', telefone:'', cpf:'', cidade:'', estado:'', fonte:'', bancoTalentos:false, observacoes:'' });}} className="px-3 py-2 rounded bg-slate-700 text-slate-200">Cancelar</button>}
          </div>
        </div>
      </div>
    </div>
  );
}

function CandidaturasTab() {
  const qc = useQueryClient();
  const { showToast } = useToast();
  const [vagaId, setVagaId] = useState('');
  const [candidatoId, setCandidatoId] = useState('');
  const { data: vagas = [] } = useQuery({ queryKey:['vagas'], queryFn: async () => (await api.get('/recrutamento/vagas')).data });
  const { data: candidatos = [] } = useQuery({ queryKey:['candidatos'], queryFn: async () => (await api.get('/recrutamento/candidatos')).data });
  const { data: candidaturas = [], isLoading } = useQuery({ queryKey:['candidaturas', vagaId], queryFn: async () => (await api.get('/recrutamento/candidaturas', { params: vagaId ? { vagaId } : {} })).data });
  const criar = useMutation({
    mutationFn: async () => api.post('/recrutamento/candidaturas', { vagaId, candidatoId, origem: 'MANUAL' }),
    onSuccess: () => { qc.invalidateQueries({queryKey:['candidaturas']}); showToast('Candidatura criada.','success'); },
    onError: () => showToast('Erro ao criar candidatura.','error')
  });
  const mover = useMutation({
    mutationFn: async ({ id, status }: { id: string; status: string }) => api.patch(`/recrutamento/candidaturas/${id}/mover`, { status }),
    onSuccess: () => { qc.invalidateQueries({queryKey:['candidaturas']}); },
    onError: () => showToast('Erro ao mover candidatura.','error')
  });

  const colunas = useMemo(() => STATUS_CANDIDATURA.map(status => ({
    status,
    items: (candidaturas as Candidatura[]).filter(c => c.status === status)
  })), [candidaturas]);

  return (
    <div className="space-y-4">
      <div className="rounded-xl border border-slate-700 p-4 flex flex-wrap gap-2 items-end">
        <div>
          <label className="block text-xs text-slate-400 mb-1">Vaga</label>
          <select className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white min-w-[220px]" value={vagaId} onChange={e=>setVagaId(e.target.value)}>
            <option value="">Todas</option>
            {vagas.map((v: Vaga) => <option key={v.id} value={v.id}>{v.titulo}</option>)}
          </select>
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">Candidato</label>
          <select className="bg-slate-900 border border-slate-700 rounded px-3 py-2 text-white min-w-[220px]" value={candidatoId} onChange={e=>setCandidatoId(e.target.value)}>
            <option value="">Selecione...</option>
            {candidatos.map((c: Candidato) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </div>
        <button disabled={!vagaId || !candidatoId || criar.isPending} onClick={()=>criar.mutate()} className="px-3 py-2 rounded bg-sky-600 text-white disabled:opacity-50">Vincular candidatura</button>
      </div>

      {isLoading ? <PageLoading text="Carregando candidaturas..." /> : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-3">
          {colunas.map(col => (
            <div key={col.status} className="rounded-xl border border-slate-700 bg-slate-900/40 p-3 min-h-[140px]">
              <div className="flex items-center justify-between mb-2">
                <h4 className="text-sm font-medium text-slate-200">{col.status}</h4>
                <span className="text-xs text-slate-500">{col.items.length}</span>
              </div>
              <div className="space-y-2">
                {col.items.map((c: Candidatura) => (
                  <div key={c.id} className="rounded-lg border border-slate-700 bg-slate-800 p-2">
                    <div className="text-sm text-white">{c.candidatoNome || c.candidato?.nome || c.candidatoId}</div>
                    <div className="text-xs text-slate-400 mb-2">{c.vagaTitulo || c.vaga?.titulo || c.vagaId}</div>
                    <select className="w-full bg-slate-900 border border-slate-700 rounded px-2 py-1 text-xs text-slate-200" value={c.status} onChange={e=>mover.mutate({id:c.id,status:e.target.value})}>
                      {STATUS_CANDIDATURA.map(s => <option key={s} value={s}>{s}</option>)}
                    </select>
                  </div>
                ))}
                {col.items.length === 0 && <div className="text-xs text-slate-500">Sem candidaturas</div>}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
