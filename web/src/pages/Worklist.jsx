import { useCallback, useState } from 'react';
import { Link } from 'react-router';
import { useErrorHandler, useLoad } from '../api/useApi.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { formatDate, gapCount } from '../words.js';

export default function Worklist() {
  const { api, user } = useAuth();
  const handleError = useErrorHandler();
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    const [tasks, patients] = await Promise.all([api.tasks(), api.patients()]);
    return { tasks, patients };
  }, [api]);
  const { data, error, reload } = useLoad(load);

  async function run(action) {
    setBusy(true);
    try {
      setMessage(await action());
    } catch (problem) {
      setMessage(handleError(problem));
    }
    await reload();
    setBusy(false);
  }

  const checkForMissedCare = () => run(async () => {
    const { newGaps, alreadyKnown } = await api.runRules();
    if (newGaps > 0) return `Found ${newGaps} new ${newGaps === 1 ? 'gap' : 'gaps'}.`;
    return alreadyKnown > 0 ? 'Nothing new. Every gap found is already on record.' : 'Nothing was missed.';
  });

  const takeTask = (task) => run(async () => {
    await api.takeTask(task.taskId);
    return `You took "${task.title}" for ${task.patientName}.`;
  });

  return (
    <>
      <div className="page-head">
        <h1>Worklist</h1>
        <button type="button" className="primary" disabled={busy} onClick={checkForMissedCare}>
          Check for missed care
        </button>
      </div>
      <p className="message" role="status">{error || message}</p>

      {data && (
        <div className="columns">
          <section aria-labelledby="tasks-title">
            <h2 id="tasks-title">Open tasks</h2>
            {data.tasks.length === 0 ? (
              <p>No open tasks. Check for missed care to look for new gaps.</p>
            ) : (
              <table>
                <thead>
                  <tr><th>Task</th><th>Patient</th><th>Found on</th><th>Owner</th></tr>
                </thead>
                <tbody>
                  {data.tasks.map((task) => (
                    <tr key={task.taskId}>
                      <td>{task.title}</td>
                      <td><Link to={`/patients/${task.patientId}`}>{task.patientName}</Link></td>
                      <td>{formatDate(task.openedOn)}</td>
                      <td>
                        {task.ownerName ?? (
                          <button type="button" className="small" disabled={busy}
                            aria-label={`Take task: ${task.title} for ${task.patientName}`}
                            onClick={() => takeTask(task)}>
                            Take task
                          </button>
                        )}
                        {task.ownerName === user.name && ' (you)'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </section>

          <section aria-labelledby="patients-title">
            <h2 id="patients-title">Patients</h2>
            <ul className="patients">
              {data.patients.map((patient) => (
                <li key={patient.id}>
                  <Link to={`/patients/${patient.id}`}>{patient.name}</Link>
                  <span className={patient.openGaps > 0 ? 'count has-gaps' : 'count'}>
                    {gapCount(patient.openGaps)}
                  </span>
                </li>
              ))}
            </ul>
          </section>
        </div>
      )}
    </>
  );
}
