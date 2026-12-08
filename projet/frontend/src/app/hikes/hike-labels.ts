const difficulties: Record<string, string> = {
  easy: 'Facile', moderate: 'Modérée', difficult: 'Difficile', 'very difficult': 'Très difficile'
};
const statuses: Record<string, string> = {
  OPEN: 'Ouverte', COMPLETE: 'Complète', CLOSED: 'Fermée', CANCELLED: 'Annulée',
  CONFIRMED: 'Confirmée', WAITLISTED: 'Liste d’attente'
};

export const difficultyOptions = Object.entries(difficulties);
export const difficultyLabel = (value: string) => difficulties[value] ?? value;
export const statusLabel = (value: string) => statuses[value] ?? value;
