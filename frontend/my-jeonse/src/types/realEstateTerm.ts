export interface RealEstateTerm {
  termId: string;
  name: string;
  keywords: string[];

  shortDescription: string;
  description: string;
  whyImportant: string;
  howToCheck: string;

  caution?: string;
  example?: string;
}
