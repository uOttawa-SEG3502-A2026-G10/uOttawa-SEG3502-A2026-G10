const inputFormatter = new Intl.DateTimeFormat('sv-SE', {
  timeZone: 'America/Toronto', dateStyle: 'short', timeStyle: 'short'
});
const displayFormatter = new Intl.DateTimeFormat('fr-CA', {
  timeZone: 'America/Toronto', dateStyle: 'medium', timeStyle: 'short'
});

export const ottawaDateTime = (date: Date) => inputFormatter.format(date).replace(' ', 'T');
export const hikeDateTimeLabel = (value: string) => displayFormatter.format(new Date(value));
export const inFuture = (value: string) => new Date(value).getTime() > Date.now();
