import { useState } from 'react';
import { useAuth } from '../auth/AuthContext.jsx';

export default function Login() {
  const { login, notice } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      await login(email.trim(), password);
    } catch (problem) {
      setError(problem.message);
      setBusy(false);
    }
  }

  return (
    <main className="login">
      <div className="login-thread" aria-hidden="true"><span /><span /></div>
      <form onSubmit={submit}>
        <h1>CareFlow</h1>
        <p>See the whole care journey, and fix what was missed.</p>

        <label htmlFor="email">Email</label>
        <input id="email" type="email" autoComplete="username" required autoFocus
          value={email} onChange={(event) => setEmail(event.target.value)} />

        <label htmlFor="password">Password</label>
        <input id="password" type="password" autoComplete="current-password" required
          value={password} onChange={(event) => setPassword(event.target.value)} />

        {(error || notice) && <p className="error" role="alert">{error || notice}</p>}

        <button type="submit" className="primary" disabled={busy}>
          {busy ? 'Logging in' : 'Log in'}
        </button>
      </form>
    </main>
  );
}
