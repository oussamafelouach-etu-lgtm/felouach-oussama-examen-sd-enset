import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

async function api(path, method = 'GET', data) {
  const response = await fetch('/api/' + path, {
    method,
    headers: data ? { 'Content-Type': 'application/json' } : {},
    body: data ? JSON.stringify(data) : undefined,
  });
  const body = await response.text();
  const isJson = response.headers.get('content-type')?.includes('json');
  const result = body && isJson ? JSON.parse(body) : null;
  if (!response.ok) {
    const fallback = response.status >= 500
      ? 'Service indisponible (HTTP ' + response.status + '). Réessayez dans quelques instants.'
      : 'Requête refusée (HTTP ' + response.status + ').';
    throw new Error(result?.message || fallback);
  }
  if (body && !isJson) throw new Error('Réponse inattendue de la passerelle.');
  return result;
}

const currency = new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' });
const statuses = { PENDING: 'En attente', EXECUTED: 'Exécuté', REJECTED: 'Rejeté', CANCELED: 'Annulé' };

function App() {
  const [tab, setTab] = useState('beneficiaries');
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [feedback, setFeedback] = useState('');
  const [conversation, setConversation] = useState([]);
  const [busy, setBusy] = useState(false);

  async function refresh() {
    const [people, payments] = await Promise.all([api('beneficiaries'), api('transfers')]);
    setBeneficiaries(people);
    setTransfers(payments);
  }

  useEffect(() => {
    refresh().catch(error => setFeedback(error.message));
    const timer = setInterval(() => refresh().catch(() => {}), 4000);
    return () => clearInterval(timer);
  }, []);

  async function run(action) {
    setBusy(true);
    setFeedback('');
    try {
      await action();
    } catch (error) {
      setFeedback(error.message);
    } finally {
      setBusy(false);
    }
  }

  function create(event, path) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = Object.fromEntries(new FormData(form));
    if (path === 'transfers') data.amount = Number(data.amount);
    run(async () => {
      await api(path, 'POST', data);
      form.reset();
      setFeedback('Demande acceptée.');
      await refresh();
    });
  }

  function ask(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const message = new FormData(form).get('message');
    run(async () => {
      const { answer } = await api('chat', 'POST', { message });
      setConversation(previous => [...previous, { message, answer }]);
      form.reset();
    });
  }

  return <main>
    <header><h1>Espace virements</h1></header>
    <nav aria-label="Sections">
      {Object.entries({ beneficiaries: 'Bénéficiaires', transfers: 'Virements', chat: 'Assistant' }).map(([id, label]) =>
        <button key={id} aria-pressed={tab === id} onClick={() => { setTab(id); setFeedback(''); }}>{label}</button>
      )}
    </nav>
    {feedback && <p role="status">{feedback}</p>}
    {tab === 'beneficiaries' && <>
      <section>
        <h2>Ajouter un bénéficiaire</h2>
        <form onSubmit={event => create(event, tab)}>
          <label>Nom<input name="lastName" required maxLength={120} /></label>
          <label>Prénom<input name="firstName" required maxLength={120} /></label>
          <label>RIB<input name="rib" inputMode="numeric" pattern="[0-9]{24}" required /></label>
          <label>Type de personne<select name="personType"><option value="PHYSICAL">Physique</option><option value="LEGAL">Morale</option></select></label>
          <button disabled={busy}>Ajouter</button>
        </form>
      </section>
      <section>
        <h2>Bénéficiaires enregistrés</h2>
        {beneficiaries.length ? <ul>{beneficiaries.map(person => <li key={person.id}>
          <strong>{person.firstName} {person.lastName}</strong><span>RIB •••• {person.rib.slice(-4)}</span>
        </li>)}</ul> : <p>Aucun bénéficiaire.</p>}
      </section>
    </>}
    {tab === 'transfers' && <>
      <section>
        <h2>Nouveau virement</h2>
        <form onSubmit={event => create(event, tab)}>
          <label>Bénéficiaire<select name="beneficiaryId" required>
            <option value="">Sélectionner</option>
            {beneficiaries.map(person => <option key={person.id} value={person.id}>{person.firstName} {person.lastName}</option>)}
          </select></label>
          <label>RIB débité<input name="sourceRib" inputMode="numeric" pattern="[0-9]{24}" required /></label>
          <label>Montant (DH)<input name="amount" type="number" step="0.01" min="100.01" required /></label>
          <label>Type<select name="type"><option value="NORMAL">Normal</option><option value="INSTANT">Instantané</option></select></label>
          <label>Description<input name="description" maxLength={500} /></label>
          <button disabled={busy || !beneficiaries.length}>Créer le virement</button>
        </form>
      </section>
      <section>
        <h2>Historique</h2>
        {transfers.length ? <ul>{transfers.map(transfer => <li key={transfer.id}>
          <strong>{currency.format(transfer.amount)}</strong>
          <span>{new Date(transfer.date).toLocaleString('fr-MA')} · {statuses[transfer.status]}</span>
          {transfer.description && <span>{transfer.description}</span>}
          {transfer.status === 'PENDING' && <div className="actions">
            {Object.entries({ EXECUTED: 'Exécuter', REJECTED: 'Rejeter', CANCELED: 'Annuler' }).map(([status, label]) =>
              <button key={status} disabled={busy} onClick={() => run(async () => {
                await api('transfers/' + transfer.id + '/status', 'PATCH', { status });
                setFeedback('Mise à jour acceptée.');
                await refresh();
              })}>{label}</button>
            )}
          </div>}
        </li>)}</ul> : <p>Aucun virement.</p>}
      </section>
    </>}
    {tab === 'chat' && <section>
      <h2>Assistant bancaire</h2>
      <div aria-live="polite">{conversation.map(({ message, answer }, index) =>
        <article key={index}><strong>{message}</strong><p>{answer}</p></article>
      )}</div>
      <form onSubmit={ask}>
        <label>Votre question<input name="message" required maxLength={2000} /></label>
        <button disabled={busy}>Envoyer</button>
      </form>
    </section>}
  </main>;
}

createRoot(document.getElementById('root')).render(<App />);
