import { Link } from 'react-router-dom';
import {
  ArrowDownRight,
  ArrowUpRight,
  BarChart3,
  DollarSign,
  Info,
  Layers,
  Target,
  TrendingUp,
  Users,
} from 'lucide-react';
import { PageLoading } from '../components/Layout';
import { useIndicadoresCampanha, useOperacaoResumo } from '../hooks/useOperacao';
import { fmtBRL, fmtNumber, fmtPct } from '../lib/format';

const STATUS_STYLE: Record<string, string> = {
  PLANEJADA: 'bg-blue-500/15 text-blue-300 border-blue-500/30',
  ATIVA: 'bg-green-500/15 text-green-400 border-green-500/30',
  PAUSADA: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
  ENCERRADA: 'bg-slate-500/15 text-slate-300 border-slate-500/30',
};

function Card({
  titulo,
  valor,
  detalhe,
  icone,
  cor,
}: {
  titulo: string;
  valor: string;
  detalhe?: string;
  icone: React.ReactNode;
  cor: string;
}) {
  return (
    <div className={`rounded-xl border border-slate-700 bg-slate-900 p-4 ${cor}`}>
      <div className="flex items-center justify-between gap-2">
        <span className="text-xs uppercase tracking-wide text-slate-400">{titulo}</span>
        {icone}
      </div>
      <div className="mt-2 text-2xl font-bold text-white">{valor}</div>
      {detalhe && <div className="mt-1 text-xs text-slate-400">{detalhe}</div>}
    </div>
  );
}

export default function Produtividade() {
  const { data: resumo, isLoading: carregandoResumo } = useOperacaoResumo();
  const { data: indicadores = [], isLoading: carregandoIndicadores } =
    useIndicadoresCampanha();

  if (carregandoResumo || carregandoIndicadores) {
    return <PageLoading text="Calculando indicadores da operação..." />;
  }

  const margemPositiva = (resumo?.margemEstimada ?? 0) >= 0;

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-2xl font-bold text-white flex items-center gap-2">
          <BarChart3 className="w-7 h-7 text-cyan-400" />
          Produtividade e Rentabilidade
        </h1>
        <p className="text-sm text-slate-400 mt-1">
          Vendas, custo estimado e margem por campanha, com base nos contratos, equipes alocadas,
          salários base, encargos, benefícios e vendas registradas.
        </p>
      </header>

      <div className="rounded-xl border border-blue-500/30 bg-blue-500/10 px-4 py-3 text-sm text-blue-200 flex items-start gap-2">
        <Info className="w-4 h-4 mt-0.5 flex-shrink-0" />
        <span>
          TMA, TME, nível de serviço e aderência à escala não aparecem aqui porque exigem
          integração com discador/PABX ou importação de arquivos. Esta tela não estima esses
          números.
        </span>
      </div>

      <section className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
        <Card
          titulo="Receita contratada / mês"
          valor={fmtBRL(resumo?.receitaContratadaMes)}
          detalhe={`${resumo?.contratosAtivos ?? 0} contrato(s) • ${fmtBRL(resumo?.receitaOperacionalMes)} em campanhas ativas`}
          icone={<DollarSign className="w-5 h-5 text-emerald-400" />}
          cor=""
        />
        <Card
          titulo="Custo estimado / mês"
          valor={fmtBRL(resumo?.custoEstimadoMes)}
          detalhe={`${resumo?.headcountAlocado ?? 0} pessoa(s) em ${resumo?.equipesAlocadas ?? 0} equipe(s)`}
          icone={<Users className="w-5 h-5 text-orange-400" />}
          cor=""
        />
        <Card
          titulo="Margem estimada"
          valor={fmtBRL(resumo?.margemEstimada)}
          detalhe={`${fmtPct(resumo?.margemPercentual)} da receita operacional ativa`}
          icone={
            margemPositiva ? (
              <ArrowUpRight className="w-5 h-5 text-green-400" />
            ) : (
              <ArrowDownRight className="w-5 h-5 text-red-400" />
            )
          }
          cor={margemPositiva ? 'ring-1 ring-green-500/20' : 'ring-1 ring-red-500/20'}
        />
        <Card
          titulo="Vendas do mês"
          valor={fmtBRL(resumo?.vendasMes)}
          detalhe="Somatório de todas as vendas registradas"
          icone={<TrendingUp className="w-5 h-5 text-cyan-400" />}
          cor=""
        />
        <Card
          titulo="Campanhas ativas"
          valor={fmtNumber(resumo?.campanhasAtivas)}
          detalhe={`${resumo?.campanhasSemMeta ?? 0} sem meta definida`}
          icone={<Layers className="w-5 h-5 text-violet-400" />}
          cor=""
        />
        <Card
          titulo="Clientes ativos"
          valor={fmtNumber(resumo?.clientesAtivos)}
          detalhe="Clientes contratantes com status ativo"
          icone={<Target className="w-5 h-5 text-pink-400" />}
          cor=""
        />
      </section>

      <section className="rounded-xl border border-slate-700 bg-slate-900 overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-700 flex items-center justify-between flex-wrap gap-2">
          <div>
            <h2 className="text-lg font-semibold text-white">Indicadores por campanha</h2>
            <p className="text-xs text-slate-400">
              Receita rateada quando o contrato possui mais de uma campanha. Custo com encargos,
              FGTS, provisões e benefícios.
              A margem global usa a receita das campanhas ativas, não o valor total contratado.
            </p>
          </div>
          <Link
            to="/operacao/campanhas"
            className="text-sm px-3 py-1.5 rounded-lg bg-slate-800 text-slate-200 hover:bg-slate-700"
          >
            Gerenciar campanhas
          </Link>
        </div>

        {indicadores.length === 0 ? (
          <div className="px-5 py-12 text-center space-y-2">
            <Layers className="w-10 h-10 text-slate-600 mx-auto" />
            <p className="text-slate-300">Nenhuma campanha cadastrada.</p>
            <p className="text-sm text-slate-500">
              Cadastre cliente, contrato e campanha para começar a acompanhar margem.
            </p>
            <Link
              to="/operacao/campanhas"
              className="inline-block mt-2 px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-500 text-white text-sm"
            >
              Criar campanha
            </Link>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm min-w-[1100px]">
              <thead className="bg-slate-800 text-slate-400">
                <tr>
                  <th className="px-4 py-3 font-medium">Campanha</th>
                  <th className="px-4 py-3 font-medium text-center">Equipes</th>
                  <th className="px-4 py-3 font-medium text-center">Headcount</th>
                  <th className="px-4 py-3 font-medium text-right">Receita rateada</th>
                  <th className="px-4 py-3 font-medium text-right">Custo estimado</th>
                  <th className="px-4 py-3 font-medium text-right">Margem</th>
                  <th className="px-4 py-3 font-medium text-right">Margem %</th>
                  <th className="px-4 py-3 font-medium text-right">Vendas mês</th>
                  <th className="px-4 py-3 font-medium text-right">Meta / atingimento</th>
                </tr>
              </thead>
              <tbody>
                {indicadores.map((indicador) => {
                  const positiva = indicador.margemEstimada >= 0;
                  return (
                    <tr
                      key={indicador.campanhaId}
                      className="border-t border-slate-700 hover:bg-slate-800/40"
                    >
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2 text-white font-medium">
                          {indicador.campanhaNome}
                          <span
                            className={`px-2 py-0.5 rounded border text-[10px] ${STATUS_STYLE[indicador.campanhaStatus] ?? STATUS_STYLE.ENCERRADA}`}
                          >
                            {indicador.campanhaStatus}
                          </span>
                          <span title={indicador.observacao}>
                            <Info className="w-3.5 h-3.5 text-slate-500" />
                          </span>
                        </div>
                        <div className="text-xs text-slate-400">
                          {indicador.clienteNome} · contrato {indicador.contratoNumero}
                        </div>
                      </td>
                      <td className="px-4 py-3 text-center text-slate-300">
                        {indicador.equipesAlocadas}
                      </td>
                      <td className="px-4 py-3 text-center text-slate-300">
                        {indicador.headcount}
                      </td>
                      <td className="px-4 py-3 text-right text-slate-300">
                        {fmtBRL(indicador.receitaMensalRateada)}
                      </td>
                      <td className="px-4 py-3 text-right text-slate-300">
                        {fmtBRL(indicador.custoMensalEstimado)}
                      </td>
                      <td
                        className={`px-4 py-3 text-right font-semibold ${
                          positiva ? 'text-green-400' : 'text-red-400'
                        }`}
                      >
                        {fmtBRL(indicador.margemEstimada)}
                      </td>
                      <td
                        className={`px-4 py-3 text-right ${
                          positiva ? 'text-green-400' : 'text-red-400'
                        }`}
                      >
                        {fmtPct(indicador.margemPercentual)}
                      </td>
                      <td className="px-4 py-3 text-right text-cyan-300">
                        {fmtBRL(indicador.vendasMes)}
                      </td>
                      <td className="px-4 py-3 text-right">
                        <div className="text-slate-300">
                          {indicador.metaVendasMensal != null
                            ? fmtBRL(indicador.metaVendasMensal)
                            : 'Sem meta'}
                        </div>
                        <div className="text-xs text-slate-500">
                          {fmtPct(indicador.atingimentoMetaPercentual)} atingido
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <p className="text-xs text-slate-500">
        A margem é gerencial e estimada: usa salário base + encargos, FGTS, provisões de 13º/férias
        e benefícios com valor empresa. As alíquotas são configuráveis; para fechamento contábil,
        use a DRE em Relatórios.
      </p>
    </div>
  );
}
