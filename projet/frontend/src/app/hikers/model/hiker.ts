export interface ProfileFields {
  names: string;
  phoneNumber: string;
  homeAddress: string;
  dateOfBirth: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  skillLevel: string;
}

export interface HikerProfile {
  email: string;
  profile: {
    names: string;
    phone: string;
    address: string;
    birthDate: string;
    skill: string;
    emergencyContact: { name: string; phone: string };
  };
  membership: string;
  certification: { number: string; issuedOn: string; expiresOn: string; level: string } | null;
}

export interface Enrollment {
  invitationCode: string;
  email: string;
  password: string;
  waiverAccepted: boolean;
  guardianName: string;
  guardianWaiverAccepted: boolean;
}

export const levels = [
  { value: 'beginner', label: 'Débutant' },
  { value: 'intermediate', label: 'Intermédiaire' },
  { value: 'advanced', label: 'Avancé' },
  { value: 'expert', label: 'Expert' }
];
