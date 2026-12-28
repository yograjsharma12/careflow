import { formatDate, statusWord } from '../words.js';

/**
 * A patient's events on one thread, oldest first.
 * An event with an open gap breaks the thread. When the gap closes, the thread joins again.
 *
 * gaps and renderGap are left out for the patient's own view, which shows no gaps.
 */
export default function Timeline({ events, gaps = [], renderGap }) {
  return (
    <ol className="timeline">
      {events.map((event) => {
        const eventGaps = gaps.filter((gap) => gap.eventId === event.id);
        const isBroken = eventGaps.some((gap) => gap.status === 'OPEN');

        return (
          <li key={event.id} id={`event-${event.id}`} className={isBroken ? 'event broken' : 'event'}>
            <span className="marker" aria-hidden="true" />
            <span className="thread" aria-hidden="true" />
            <time dateTime={event.eventDate}>{formatDate(event.eventDate)}</time>
            <div className="event-body">
              <h3>{event.description}</h3>
              <p className="event-meta">
                {statusWord(event.status)}, {event.source}
              </p>
              {eventGaps.map((gap) => <div key={gap.id}>{renderGap(gap, event)}</div>)}
            </div>
          </li>
        );
      })}
    </ol>
  );
}
