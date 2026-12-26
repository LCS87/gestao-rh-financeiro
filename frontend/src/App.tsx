import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { ConfirmProvider } from './components/ConfirmDialog';
import { ErrorBoundary } from './components/ErrorBoundary';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';
import { ToastProvider } from './components/Toast';
import { AuthProvider } from './contexts/AuthContext';
import { QueryProvider } from './hooks/useApi';

const AdmissoesDemissoes = lazy(() =>
  import('./pages/AdmissoesDemissoes').then((m) => ({ default: m.AdmissoesDemissoes })),
);
const Recrutamento = lazy(() =>
  import('./pages/Recrutamento').then((m) => ({ default: m.Recrutamento })),
);
const Avaliacoes = lazy(() => import('./pages/Avaliacoes'));
const Beneficios = lazy(() => import('./pages/Beneficios'));
const Escalas = lazy(() =>
  import('./pages/Escalas').then((m) => ({ default: m.Escalas })),
);
const Cargos = lazy(() => import('./pages/Cargos'));
const Campanhas = lazy(() => import('./pages/Campanhas'));
const Clientes = lazy(() => import('./pages/Clientes'));
const Contratos = lazy(() => import('./pages/Contratos'));
const DashboardPage = lazy(() => import('./pages/Dashboard'));
const Departamentos = lazy(() => import('./pages/Departamentos'));
const Documentos = lazy(() => import('./pages/Documentos'));
const Equipes = lazy(() => import('./pages/Equipes'));
const Ferias = lazy(() =>
  import('./pages/Ferias').then((m) => ({ default: m.Ferias })),
);
const FluxoCaixa = lazy(() =>
  import('./pages/FluxoCaixa').then((m) => ({ default: m.FluxoCaixa })),
);
const FuncionariosPage = lazy(() =>
  import('./pages/Funcionarios').then((m) => ({ default: m.FuncionariosPage })),
);
const Holerites = lazy(() =>
  import('./pages/Holerites').then((m) => ({ default: m.Holerites })),
);
const LoginPage = lazy(() =>
  import('./pages/LoginPage').then((m) => ({ default: m.LoginPage })),
);
const Mural = lazy(() => import('./pages/Mural'));
const Ponto = lazy(() =>
  import('./pages/Ponto').then((m) => ({ default: m.Ponto })),
);
const Comissoes = lazy(() =>
  import('./pages/Comissoes').then((m) => ({ default: m.Comissoes })),
);
const Produtividade = lazy(() => import('./pages/Produtividade'));
const Relatorios = lazy(() =>
  import('./pages/Relatorios').then((m) => ({ default: m.Relatorios })),
);
const SettingsPage = lazy(() => import('./pages/Settings'));
const VendasPage = lazy(() =>
  import('./pages/Vendas').then((m) => ({ default: m.VendasPage })),
);

function App() {
  return (
    <ErrorBoundary>
      <QueryProvider>
        <AuthProvider>
          <ToastProvider>
            <ConfirmProvider>
              <Suspense fallback={<div className="p-8 text-slate-400">Carregando...</div>}>
                <Routes>
                <Route path="/login" element={<LoginPage />} />
                <Route path="/" element={<Navigate to="/dashboard" replace />} />
                <Route
                  path="/dashboard"
                  element={
                    <ProtectedRoute>
                      <Layout>
                        <DashboardPage />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/employees"
                  element={
                    <ProtectedRoute requiredLevel="admin">
                      <Layout>
                        <FuncionariosPage />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/sales"
                  element={
                    <ProtectedRoute requiredLevel="user">
                      <Layout>
                        <VendasPage />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/departamentos"
                  element={
                    <ProtectedRoute requiredLevel="admin">
                      <Layout>
                        <Departamentos />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/cargos"
                  element={
                    <ProtectedRoute requiredLevel="admin">
                      <Layout>
                        <Cargos />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/fluxo-caixa"
                  element={
                    <ProtectedRoute requiredLevel="financeiro">
                      <Layout>
                        <FluxoCaixa />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/holerites"
                  element={
                    <ProtectedRoute requiredLevel="rh">
                      <Layout>
                        <Holerites />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ferias"
                  element={
                    <ProtectedRoute requiredLevel="rh">
                      <Layout>
                        <Ferias />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/avaliacoes"
                  element={
                    <ProtectedRoute requiredLevel="rh">
                      <Layout>
                        <Avaliacoes />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/mural"
                  element={
                    <ProtectedRoute requiredLevel="user">
                      <Layout>
                        <Mural />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/beneficios"
                  element={
                    <ProtectedRoute requiredLevel="rh">
                      <Layout>
                        <Beneficios />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/documentos"
                  element={
                    <ProtectedRoute requiredLevel="rh">
                      <Layout>
                        <Documentos />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ponto"
                  element={
                    <ProtectedRoute requiredLevel="supervisor">
                      <Layout>
                        <Ponto />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/escalas"
                  element={
                    <ProtectedRoute requiredLevel="supervisor">
                      <Layout>
                        <Escalas />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/admissoes-demissoes"
                  element={
                    <ProtectedRoute requiredLevel="rh">
                      <Layout>
                        <AdmissoesDemissoes />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/recrutamento"
                  element={
                    <ProtectedRoute requiredLevel="rh">
                      <Layout>
                        <Recrutamento />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/comissoes"
                  element={
                    <ProtectedRoute requiredLevel="supervisor">
                      <Layout>
                        <Comissoes />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/clientes"
                  element={
                    <ProtectedRoute
                      allowedRoles={['ADMIN', 'FINANCEIRO', 'SUPERVISOR', 'RH', 'TI']}
                    >
                      <Layout>
                        <Clientes />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/contratos"
                  element={
                    <ProtectedRoute
                      allowedRoles={['ADMIN', 'FINANCEIRO', 'SUPERVISOR', 'RH', 'TI']}
                    >
                      <Layout>
                        <Contratos />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/operacao"
                  element={<Navigate to="/operacao/produtividade" replace />}
                />
                <Route
                  path="/operacao/campanhas"
                  element={
                    <ProtectedRoute
                      allowedRoles={['ADMIN', 'FINANCEIRO', 'SUPERVISOR', 'RH', 'TI']}
                    >
                      <Layout>
                        <Campanhas />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/operacao/equipes"
                  element={
                    <ProtectedRoute
                      allowedRoles={['ADMIN', 'FINANCEIRO', 'SUPERVISOR', 'RH', 'TI']}
                    >
                      <Layout>
                        <Equipes />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/operacao/produtividade"
                  element={
                    <ProtectedRoute
                      allowedRoles={['ADMIN', 'FINANCEIRO', 'SUPERVISOR', 'RH', 'TI']}
                    >
                      <Layout>
                        <Produtividade />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/relatorios"
                  element={
                    <ProtectedRoute requiredLevel="financeiro">
                      <Layout>
                        <Relatorios />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/settings"
                  element={
                    <ProtectedRoute requiredLevel="ti">
                      <Layout>
                        <SettingsPage />
                      </Layout>
                    </ProtectedRoute>
                  }
                />
                <Route path="*" element={<Navigate to="/dashboard" replace />} />
                </Routes>
              </Suspense>
            </ConfirmProvider>
          </ToastProvider>
        </AuthProvider>
      </QueryProvider>
    </ErrorBoundary>
  );
}

export default App;
