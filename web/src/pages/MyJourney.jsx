import { useCallback } from 'react';
import { useLoad } from '../api/useApi.js';
import { useAuth } from '../auth/AuthContext.jsx';
import Timeline from '../components/Timeline.jsx';

export default function MyJourney() {
  const { api } = useAuth();
  const load = useCallback(() => api.myJourney(), [api]);
  const { data: events, error } = useLoad(load);

  return (
    <>
      <div className="page-head"><h1>My journey</h1></div>
      <p className="intro">Your visits, tests and referrals in one place. To change anything, contact your clinic.</p>
      {error && <p className="error" role="alert">{error}</p>}
      {events && <Timeline events={events} />}
    </>
  );
}
