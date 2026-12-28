import { formatDate } from '../words.js';

const SECTIONS = [
  ['whatHappened', 'What happened'],
  ['pending', 'What is pending'],
  ['missing', 'What is missing'],
  ['nextSteps', 'Possible next steps'],
];

/** The AI brief. Every statement links to the event it is based on, so it can be checked. */
export default function BriefPanel({ result, events }) {
  const { label, brief } = result;

  return (
    <section className="brief" aria-label="AI brief">
      <p className="brief-label">
        {label}
        {brief.provider === 'mock' && '. Written by a demo stand-in, not a real AI model.'}
      </p>
      <div className="brief-sections">
        {SECTIONS.map(([key, title]) => (
          <div key={key}>
            <h3>{title}</h3>
            {brief[key].length === 0 ? <p>Nothing recorded.</p> : (
              <ul>
                {brief[key].map((statement) => (
                  <li key={statement.text + statement.sourceEventIds}>
                    {statement.text}{' '}
                    {statement.sourceEventIds.map((id) => <Source key={id} event={events.find((e) => e.id === id)} />)}
                  </li>
                ))}
              </ul>
            )}
          </div>
        ))}
      </div>
    </section>
  );
}

function Source({ event }) {
  return (
    <a href={`#event-${event.id}`} className="source" title={`${event.description}, ${formatDate(event.eventDate)}`}
      aria-label={`Source: ${event.description}, ${formatDate(event.eventDate)}`}>
      E{event.id}
    </a>
  );
}
