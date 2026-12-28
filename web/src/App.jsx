import { Navigate, Route, Routes } from 'react-router';
import { useAuth } from './auth/AuthContext.jsx';
import Layout from './components/Layout.jsx';
import AccessDenied from './pages/AccessDenied.jsx';
import Login from './pages/Login.jsx';
import MyJourney from './pages/MyJourney.jsx';
import PatientPage from './pages/PatientPage.jsx';
import Worklist from './pages/Worklist.jsx';

export default function App() {
  const { user } = useAuth();

  if (!user) {
    // Go back to the start, so the next person does not land on the last person's page.
    return (
      <>
        <Navigate to="/" replace />
        <Login />
      </>
    );
  }

  const home = user.role === 'COORDINATOR' ? '/worklist' : '/my-journey';

  // There are no role checks on these pages. The backend decides, and answers 403 if needed.
  return (
    <Layout>
      <Routes>
        <Route path="/worklist" element={<Worklist />} />
        <Route path="/patients/:patientId" element={<PatientPage />} />
        <Route path="/my-journey" element={<MyJourney />} />
        <Route path="/access-denied" element={<AccessDenied />} />
        <Route path="*" element={<Navigate to={home} replace />} />
      </Routes>
    </Layout>
  );
}
