import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import {
  useSalesData,
  useResumoVendas,
  useHistoricoGlobal,
  useDashboardIndicators,
} from '../hooks/useApi';
import { useOperacaoResumo } from '../hooks/useOperacao';
import { fmtBRL, fmtPct } from '../lib/format';
import {
  Zap,
  Building2,
  Trophy,
  Activity,
  Users,
  DollarSign,
  BarChart3,
  Target,
  LineChart,
  Briefcase,
  Award,
  Wrench,
  Crown,
  User,
  TrendingUp,
} from 'lucide-react';
import { 
  LineChart as RechartsLineChart, 
  Line, 
  XAxis, 
  YAxis, 
  CartesianGrid, 
  Tooltip, 
  Legend, 
  ResponsiveContainer 
} from 'recharts';
import { StatCard } from '../components/StatCard';



export default function DashboardPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const { data: vendasResumo } = useResumoVendas();
  const { data: vendasRanking } = useSalesData();
  const { data: historicoGlobalArray } = useHistoricoGlobal(30);
  const { data: indicadores } = useDashboardIndicators();
  const { data: operacao } = useOperacaoResumo(user?.level !== 'user');
  const [showDesempenhoModal, setShowDesempenhoModal] = useState(false);
  const [showMetasModal, setShowMetasModal] = useState(false);

  const meuDesempenho = (vendasRanking || []).find((v) => v.id === user?.id);
  const progressoMeta =
    meuDesempenho && meuDesempenho.metaDiaria > 0
      ? Math.min(100, Math.round((meuDesempenho.vendasDiarias / meuDesempenho.metaDiaria) * 100))
      : 0;

  const totalEquipeHoje = (vendasRanking || []).reduce((total, v) => total + v.vendasDiarias, 0);
  const metaEquipeHoje = (vendasRanking || []).reduce((total, v) => total + v.metaDiaria, 0);
  const progressoEquipe =
    metaEquipeHoje > 0 ? Math.min(100, Math.round((totalEquipeHoje / metaEquipeHoje) * 100)) : 0;

  const topSellers = (vendasRanking || []).slice(0, 3).map(seller => ({
    name: seller.nome,
    sales: `R$ ${seller.vendasDiarias.toLocaleString()}`,
    trend: seller.vendasDiarias >= seller.metaDiaria ? '✅ Batida' : '⏳ Atrás'
  }));

  // Stat cards config with static classes for Tailwind 4 compatibility
  const adminStatCards = [
    {
      icon: <Users className="w-6 h-6 text-white" />,
      value: indicadores?.headcount != null ? String(indicadores.headcount) : '—',
      label: 'Funcionários Ativos',
      trend: indicadores?.emFerias ? `${indicadores.emFerias} em férias` : 'Base real',
      trendColor: 'text-green-400',
      gradient: 'from-blue-500 to-blue-600',
      hoverBorder: 'hover:border-blue-500/50',
      hoverShadow: 'hover:shadow-blue-500/10',
      hoverBg: 'hover:bg-blue-500/5',
    },
    {
      icon: <DollarSign className="w-6 h-6 text-white" />,
      value: fmtBRL(Number(vendasResumo?.totalMensal || 0)),
      label: 'Vendas do Mês',
      trend: '(Base Real)',
      trendColor: 'text-green-400',
      gradient: 'from-green-500 to-green-600',
      hoverBorder: 'hover:border-green-500/50',
      hoverShadow: 'hover:shadow-green-500/10',
      hoverBg: 'hover:bg-green-500/5',
    },
    {
      icon: <TrendingUp className="w-6 h-6 text-white" />,
      value: fmtBRL(operacao?.receitaContratadaMes),
      label: 'Receita Contratada',
      trend: `${operacao?.contratosAtivos ?? 0} contrato(s) ativo(s)`,
      trendColor: 'text-emerald-400',
      gradient: 'from-emerald-500 to-emerald-600',
      hoverBorder: 'hover:border-emerald-500/50',
      hoverShadow: 'hover:shadow-emerald-500/10',
      hoverBg: 'hover:bg-emerald-500/5',
    },
    {
      icon: <BarChart3 className="w-6 h-6 text-white" />,
      value: fmtBRL(operacao?.margemEstimada),
      label: 'Margem Estimada',
      trend: fmtPct(operacao?.margemPercentual),
      trendColor:
        (operacao?.margemEstimada ?? 0) >= 0 ? 'text-green-400' : 'text-red-400',
      gradient: 'from-orange-500 to-orange-600',
      hoverBorder: 'hover:border-orange-500/50',
      hoverShadow: 'hover:shadow-orange-500/10',
      hoverBg: 'hover:bg-orange-500/5',
    },
  ];

  const userStatCards = [
    {
      icon: <DollarSign className="w-6 h-6 text-white" />,
      value: fmtBRL(meuDesempenho?.vendasMensais),
      label: 'Minhas Vendas',
      trend: '(Mês Atual)',
      trendColor: 'text-green-400',
      gradient: 'from-green-500 to-green-600',
      hoverBorder: 'hover:border-green-500/50',
      hoverShadow: 'hover:shadow-green-500/10',
      hoverBg: 'hover:bg-green-500/5',
    },
    {
      icon: <Target className="w-6 h-6 text-white" />,
      value: fmtBRL(meuDesempenho?.metaDiaria),
      label: 'Meta Diária',
      trend: '',
      trendColor: 'text-blue-400',
      gradient: 'from-blue-500 to-blue-600',
      hoverBorder: 'hover:border-blue-500/50',
      hoverShadow: 'hover:shadow-blue-500/10',
      hoverBg: 'hover:bg-blue-500/5',
      progress: progressoMeta,
    },
    {
      icon: <LineChart className="w-6 h-6 text-white" />,
      value: fmtBRL(meuDesempenho?.vendasDiarias),
      label: 'Vendas Hoje',
      trend: 'Base real',
      trendColor: 'text-cyan-400',
      gradient: 'from-purple-500 to-purple-600',
      hoverBorder: 'hover:border-purple-500/50',
      hoverShadow: 'hover:shadow-purple-500/10',
      hoverBg: 'hover:bg-purple-500/5',
    },
    {
      icon: <Award className="w-6 h-6 text-white" />,
      value: `${progressoMeta}%`,
      label: 'Progresso da Meta',
      trend: progressoMeta >= 100 ? 'Meta batida' : 'Abaixo da meta',
      trendColor: progressoMeta >= 100 ? 'text-green-400' : 'text-amber-400',
      gradient: 'from-orange-500 to-orange-600',
      hoverBorder: 'hover:border-orange-500/50',
      hoverShadow: 'hover:shadow-orange-500/10',
      hoverBg: 'hover:bg-orange-500/5',
    },
  ];

  const quickActionsAdmin = [
    { to: '/employees', icon: <Users className="w-6 h-6 text-white" />, label: 'Funcionários', color: 'blue' },
    { to: '/sales', icon: <DollarSign className="w-6 h-6 text-white" />, label: 'Vendas', color: 'green' },
    { to: '/departamentos', icon: <Building2 className="w-6 h-6 text-white" />, label: 'Departamentos', color: 'purple' },
    { to: '/cargos', icon: <Briefcase className="w-6 h-6 text-white" />, label: 'Cargos', color: 'orange' },
  ];

  const quickActionsSupervisor = [
    { onClick: () => navigate('/sales'), icon: <DollarSign className="w-6 h-6 text-white" />, label: 'Minhas Vendas', color: 'green' },
    { onClick: () => setShowDesempenhoModal(true), icon: <LineChart className="w-6 h-6 text-white" />, label: 'Desempenho da Equipe', color: 'blue' },
    { onClick: () => setShowMetasModal(true), icon: <Target className="w-6 h-6 text-white" />, label: 'Metas da Equipe', color: 'purple' },
  ];

  const quickActionsUser = [
    { onClick: () => navigate('/sales'), icon: <DollarSign className="w-6 h-6 text-white" />, label: 'Minhas Vendas', color: 'green' },
    { onClick: () => navigate('/sales'), icon: <Target className="w-6 h-6 text-white" />, label: 'Minhas Metas', color: 'purple' },
  ];

  const quickActions = 
    (user?.level === 'ti' || user?.level === 'admin') ? quickActionsAdmin 
    : user?.level === 'supervisor' ? quickActionsSupervisor 
    : quickActionsUser;

  // Helper for static action colors
  const actionColorMap: Record<string, string> = {
    blue: 'from-blue-500/10 to-blue-600/5 border-blue-500/20 hover:border-blue-500/50 hover:bg-blue-500/10 shadow-blue-500/20 from-blue-500 to-blue-600',
    green: 'from-green-500/10 to-green-600/5 border-green-500/20 hover:border-green-500/50 hover:bg-green-500/10 shadow-green-500/20 from-green-500 to-green-600',
    purple: 'from-purple-500/10 to-purple-600/5 border-purple-500/20 hover:border-purple-500/50 hover:bg-purple-500/10 shadow-purple-500/20 from-purple-500 to-purple-600',
    orange: 'from-orange-500/10 to-orange-600/5 border-orange-500/20 hover:border-orange-500/50 hover:bg-orange-500/10 shadow-orange-500/20 from-orange-500 to-orange-600',
  };

  const statCards = user?.level === 'user' ? userStatCards 
    : user?.level === 'supervisor' ? adminStatCards.slice(0, 2)
    : adminStatCards;

  return (
    <div className="space-y-6 md:space-y-8 max-w-[1600px] mx-auto">
      {/* Header Moderno com Gradient */}
      <div className="relative overflow-hidden rounded-3xl bg-slate-800 border border-slate-700 p-6 md:p-10">
        <div className="absolute top-0 right-0 w-full md:w-1/2 h-full bg-gradient-to-l from-blue-500/10 to-transparent pointer-events-none" />
        <div className="relative z-10 flex flex-col md:flex-row justify-between items-center gap-6">
          <div className="flex flex-col md:flex-row items-center gap-6 text-center md:text-left">
            <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-blue-500 to-purple-600 flex items-center justify-center shadow-lg shadow-blue-500/20">
              {user?.level === 'ti' ? (
                <Wrench className="w-8 h-8 text-white" />
              ) : user?.level === 'admin' ? (
                <Crown className="w-8 h-8 text-white" />
              ) : user?.level === 'supervisor' ? (
                <Trophy className="w-8 h-8 text-white" />
              ) : (
                <User className="w-8 h-8 text-white" />
              )}
            </div>
            <div>
              <h1 className="text-3xl md:text-4xl font-bold text-white tracking-tight">Olá, {user?.name}!</h1>
              <p className="text-slate-400 mt-1 text-lg">Bem-vindo ao centro de comando da plataforma</p>
              <div className="flex items-center gap-2 mt-4 flex-wrap justify-center md:justify-start">
                <span className="px-3 py-1 bg-slate-700/50 rounded-full text-xs font-medium text-slate-300 border border-slate-600">
                  {new Date().toLocaleDateString('pt-BR', {
                    weekday: 'long',
                    year: 'numeric',
                    month: 'long',
                    day: 'numeric',
                  })}
                </span>
                <span
                  className={`px-3 py-1 rounded-full text-xs font-bold border ${
                    user?.level === 'ti'
                      ? 'bg-purple-500/20 text-purple-400 border-purple-500/30'
                      : user?.level === 'admin'
                        ? 'bg-blue-500/10 text-blue-400 border-blue-500/30'
                        : user?.level === 'supervisor'
                          ? 'bg-orange-500/10 text-orange-400 border-orange-500/30'
                          : 'bg-green-500/10 text-green-400 border-green-500/30'
                  }`}
                >
                  {user?.level === 'ti' ? 'Nível: Controle Total' :
                   user?.level === 'admin' ? 'Nível: Administrador' :
                   user?.level === 'supervisor' ? 'Nível: Supervisor' : 'Nível: Vendedor'}
                </span>
              </div>
            </div>
          </div>
          <div className="bg-slate-700/30 backdrop-blur rounded-2xl p-4 md:p-6 border border-slate-600/50 min-w-[200px]">
            <p className="text-slate-400 text-xs font-bold uppercase tracking-wider mb-1">
              {user?.level === 'user' ? 'Suas vendas' : 'Faturamento Total'}
            </p>
            <div className="text-3xl font-black text-white">
              R$ {user?.level === 'user' 
                ? ((vendasRanking || []).find(v => v.id === user?.id)?.vendasMensais || 0).toLocaleString() 
                : (vendasResumo?.totalMensal || 0).toLocaleString()}
            </div>
            <div className="flex items-center gap-1 mt-1">
              <TrendingUp className="w-3 h-3 text-green-400" />
              <span className="text-xs text-green-400 font-medium">Tempo Real</span>
            </div>
          </div>
        </div>
      </div>

      {/* Stat Cards Layout - Responsive Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 md:gap-6">
        {statCards.map((card) => (
          <StatCard key={card.label} {...card} />
        ))}
      </div>

      {/* Main Content Sections */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 md:gap-8">
        {/* Left Column (2/3) */}
        <div className="lg:col-span-2 space-y-6 md:space-y-8">
          {/* Quick Actions */}
          <div className="rounded-2xl bg-slate-800 border border-slate-700 p-6 shadow-xl">
            <h2 className="text-xl font-bold text-white mb-6 flex items-center gap-2">
              <Zap className="w-5 h-5 text-yellow-400 fill-yellow-400/20" />
              Ações Rápidas
            </h2>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
              {quickActions.map((action) => {
                const colors = actionColorMap[action.color].split(' ');
                const gradientFrom = colors[0];
                const gradientTo = colors[1];
                const borderNormal = colors[2];
                const borderHover = colors[3];
                const bgHover = colors[4];
                const shadow = colors[5];
                const iconGradientFrom = colors[6];
                const iconGradientTo = colors[7];

                return (
                  <button
                    key={action.label}
                    onClick={() => {
                      if ('onClick' in action && typeof action.onClick === 'function') {
                        action.onClick();
                      } else if ('to' in action && typeof action.to === 'string') {
                        navigate(action.to);
                      }
                    }}
                    className={`group p-4 rounded-xl bg-gradient-to-br ${gradientFrom} ${gradientTo} border ${borderNormal} ${borderHover} ${bgHover} transition-all duration-300 text-center flex flex-col items-center`}
                  >
                    <div className={`w-12 h-12 mb-3 rounded-xl bg-gradient-to-br ${iconGradientFrom} ${iconGradientTo} flex items-center justify-center shadow-lg ${shadow} group-hover:scale-110 transition-transform`}>
                      {action.icon}
                    </div>
                    <span className="text-xs font-bold text-slate-300 group-hover:text-white uppercase tracking-tight">
                      {action.label}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Painel de Operação — dados reais de campanhas/equipes */}
          {user?.level !== 'user' && (
            <div className="rounded-2xl bg-slate-800 border border-slate-700 p-6 shadow-xl">
              <div className="flex flex-wrap items-center justify-between gap-2 mb-6">
                <h2 className="text-xl font-bold text-white flex items-center gap-2">
                  <Activity className="w-5 h-5 text-cyan-400" />
                  Operação
                </h2>
                <button
                  onClick={() => navigate('/operacao/produtividade')}
                  className="text-xs px-3 py-1.5 rounded-lg bg-slate-700/50 text-slate-300 hover:bg-slate-700 hover:text-white transition-colors"
                >
                  Ver produtividade
                </button>
              </div>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                {[
                  { label: 'Campanhas ativas', value: operacao?.campanhasAtivas ?? 0 },
                  { label: 'Equipes alocadas', value: operacao?.equipesAlocadas ?? 0 },
                  { label: 'Headcount alocado', value: operacao?.headcountAlocado ?? 0 },
                  { label: 'Campanhas sem meta', value: operacao?.campanhasSemMeta ?? 0 },
                ].map((item) => (
                  <div
                    key={item.label}
                    className="rounded-xl bg-slate-700/20 border border-slate-600/50 p-4"
                  >
                    <div className="text-2xl font-black text-white">
                      {item.value.toLocaleString('pt-BR')}
                    </div>
                    <div className="text-[10px] text-slate-500 uppercase font-bold tracking-wider mt-1">
                      {item.label}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Gráfico de Desempenho (Últimos 30 Dias) */}
          {user?.level !== 'user' && (
          <div className="rounded-2xl bg-slate-800 border border-slate-700 p-6 shadow-xl">
            <h2 className="text-xl font-bold text-white mb-6 flex items-center gap-2">
              <BarChart3 className="w-5 h-5 text-blue-400" />
              Desempenho de Vendas (Últimos 30 Dias)
            </h2>
            <div className="h-[350px] w-full">
              <ResponsiveContainer width="100%" height="100%">
                <RechartsLineChart data={historicoGlobalArray || []}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#334155" vertical={false} />
                  <XAxis
                    dataKey="data"
                    stroke="#64748b"
                    fontSize={11}
                    tickLine={false}
                    axisLine={false}
                    dy={10}
                  />
                  <YAxis
                    stroke="#64748b"
                    fontSize={11}
                    tickLine={false}
                    axisLine={false}
                    tickFormatter={(value: number) => `R$ ${value/1000}k`}
                  />
                  <Tooltip
                    contentStyle={{ backgroundColor: '#0f172a', border: '1px solid #334155', borderRadius: '12px', color: '#fff' }}
                    itemStyle={{ color: '#60a5fa' }}
                    cursor={{ stroke: '#334155', strokeWidth: 2 }}
                  />
                  <Legend iconType="circle" wrapperStyle={{ paddingTop: '20px' }} />
                  <Line
                    type="monotone"
                    dataKey="vendas"
                    name="Período Atual"
                    stroke="#3b82f6"
                    strokeWidth={4}
                    dot={{ fill: '#3b82f6', strokeWidth: 2, r: 4 }}
                    activeDot={{ r: 8, strokeWidth: 0 }}
                  />
                  <Line
                    type="monotone"
                    dataKey="meta"
                    name="Meta"
                    stroke="#94a3b8"
                    strokeWidth={2}
                    strokeDasharray="8 8"
                    dot={false}
                  />
                </RechartsLineChart>
              </ResponsiveContainer>
            </div>
          </div>
          )}
        </div>

        {/* Right Column (1/3) */}
        <div className="space-y-6 md:space-y-8">
          {/* Top Vendedores */}
          {(user?.level === 'ti' || user?.level === 'admin' || user?.level === 'supervisor') && (
            <div className="rounded-2xl bg-slate-800 border border-slate-700 p-6 shadow-xl">
              <h2 className="text-lg font-bold text-white mb-6 flex items-center gap-2">
                <Trophy className="w-5 h-5 text-yellow-400 fill-yellow-400/10" />
                Top Vendedores
              </h2>
              <div className="space-y-3">
                {topSellers.map((seller, index) => (
                  <div
                    key={seller.name}
                    className="group flex items-center gap-4 p-3 rounded-xl bg-slate-700/20 border border-slate-600/30 hover:border-blue-500/30 transition-all"
                  >
                    <div
                      className={`w-10 h-10 rounded-full flex items-center justify-center text-sm font-black ring-2 ring-offset-2 ring-offset-slate-800 ${
                        index === 0
                          ? 'bg-gradient-to-br from-yellow-300 to-yellow-600 text-black ring-yellow-500/50'
                          : index === 1
                            ? 'bg-gradient-to-br from-slate-200 to-slate-400 text-black ring-slate-400/50'
                            : 'bg-gradient-to-br from-orange-500 to-orange-800 text-white ring-orange-600/50'
                      }`}
                    >
                      {index + 1}
                    </div>
                    <div className="flex-1">
                      <div className="text-sm font-bold text-white group-hover:text-blue-400 transition-colors uppercase tracking-tight">{seller.name}</div>
                      <div className="text-xs text-slate-500 font-medium">{seller.sales} faturados</div>
                    </div>
                    <div className="flex flex-col items-end">
                      <span className="text-xs text-green-400 font-black">{seller.trend}</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Resumo financeiro da operação */}
          {user?.level !== 'user' && (
            <div className="rounded-2xl bg-slate-800 border border-slate-700 p-6 shadow-xl">
              <h2 className="text-lg font-bold text-white mb-6 flex items-center gap-2">
                <DollarSign className="w-5 h-5 text-emerald-400" />
                Resumo da Operação
              </h2>
              <div className="space-y-4">
                {[
                  {
                    label: 'Receita contratada / mês',
                    value: fmtBRL(operacao?.receitaContratadaMes),
                    color: 'text-white',
                  },
                  {
                    label: 'Receita operacional ativa',
                    value: fmtBRL(operacao?.receitaOperacionalMes),
                    color: 'text-emerald-300',
                  },
                  {
                    label: 'Custo estimado / mês',
                    value: fmtBRL(operacao?.custoEstimadoMes),
                    color: 'text-slate-300',
                  },
                  {
                    label: 'Vendas do mês',
                    value: fmtBRL(operacao?.vendasMes),
                    color: 'text-cyan-400',
                  },
                  {
                    label: 'Margem estimada',
                    value: fmtBRL(operacao?.margemEstimada),
                    color:
                      (operacao?.margemEstimada ?? 0) >= 0 ? 'text-green-400' : 'text-red-400',
                  },
                ].map((item) => (
                  <div
                    key={item.label}
                    className="flex items-center justify-between gap-2 border-b border-slate-700/60 pb-3 last:border-0 last:pb-0"
                  >
                    <span className="text-sm text-slate-400">{item.label}</span>
                    <span className={`text-sm font-bold ${item.color}`}>{item.value}</span>
                  </div>
                ))}
              </div>
              <button
                onClick={() => navigate('/operacao/produtividade')}
                className="mt-5 w-full px-3 py-2 rounded-lg bg-emerald-500/15 border border-emerald-500/30 text-emerald-300 text-sm font-medium hover:bg-emerald-500/25 transition-colors"
              >
                Abrir indicadores por campanha
              </button>
            </div>
          )}

        </div>
      </div>

      {/* MODAL: Desempenho da Equipe (Supervisor) */}
      {showDesempenhoModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4">
          <div className="bg-slate-800 border border-slate-700 rounded-2xl p-6 w-full max-w-2xl max-h-[80vh] overflow-y-auto">
            <div className="flex justify-between items-center mb-6">
              <h3 className="text-xl font-bold text-white flex items-center gap-2">
                <LineChart className="w-5 h-5 text-blue-400" />
                Desempenho da Equipe (Hoje)
              </h3>
              <button onClick={() => setShowDesempenhoModal(false)} className="text-slate-400 hover:text-white">
                ✕
              </button>
            </div>
            <div className="space-y-4">
              {topSellers.map((seller, idx) => (
                <div key={idx} className="flex items-center justify-between p-4 bg-slate-700/50 rounded-xl border border-slate-600/50">
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full bg-slate-600 flex items-center justify-center text-sm font-bold text-white">
                      {idx + 1}
                    </div>
                    <div>
                      <div className="text-white font-medium">{seller.name}</div>
                      <div className="text-xs text-slate-400">Ativo</div>
                    </div>
                  </div>
                  <div className="text-right">
                    <div className="text-white font-bold">{seller.sales}</div>
                    <div className="text-xs text-green-400">{seller.trend}</div>
                  </div>
                </div>
              ))}
              <p className="text-center text-sm text-slate-500 mt-4">Somente vendedores ativos da sua equipe.</p>
            </div>
          </div>
        </div>
      )}

      {/* MODAL: Metas da Equipe (Supervisor) */}
      {showMetasModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4">
          <div className="bg-slate-800 border border-slate-700 rounded-2xl p-6 w-full max-w-xl">
            <div className="flex justify-between items-center mb-6">
              <h3 className="text-xl font-bold text-white flex items-center gap-2">
                <Target className="w-5 h-5 text-purple-400" />
                Metas da Equipe
              </h3>
              <button onClick={() => setShowMetasModal(false)} className="text-slate-400 hover:text-white">
                ✕
              </button>
            </div>
            <div className="space-y-6">
              <div className="p-4 bg-slate-700/50 rounded-xl border border-slate-600/50 text-center">
                <div className="text-sm text-slate-400 mb-1">Vendas da Equipe (Hoje)</div>
                <div className="text-4xl font-black text-white">{fmtBRL(totalEquipeHoje)}</div>
              </div>
              <div>
                <div className="flex justify-between text-sm mb-2">
                  <span className="text-slate-300">
                    Progresso da Meta Diária ({fmtBRL(metaEquipeHoje)})
                  </span>
                  <span className="text-blue-400 font-bold">{progressoEquipe}%</span>
                </div>
                <div className="h-3 w-full bg-slate-700 rounded-full overflow-hidden">
                  <div
                    className="h-full bg-gradient-to-r from-blue-500 to-cyan-400 rounded-full transition-all"
                    style={{ width: `${progressoEquipe}%` }}
                  />
                </div>
                <div className="text-right text-xs text-slate-500 mt-2">
                  {metaEquipeHoje > totalEquipeHoje
                    ? `Faltam ${fmtBRL(metaEquipeHoje - totalEquipeHoje)} para atingir a meta`
                    : 'Meta diária atingida'}
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
