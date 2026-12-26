export type EvolutionStatus = 'COMPUTED' | 'END_MISSING' | 'START_ZERO' | 'START_MISSING';

export interface EntrepreneurResult {
  id: string;
  start: number | null;
  mid: number | null;
  end: number | null;
  evolutionPercent: number | null;
  evolutionAbsolute: number | null;
  provisionalPercent: number | null;
  status: EvolutionStatus;
  atypical: boolean;
  inGroup: boolean;
  warnings: string[];
}

export interface GroupResult {
  totalStart: number;
  totalEnd: number;
  evolutionPercent: number | null;
  evolutionPercentWithoutAtypical: number | null;
  includedIds: string[];
  excludedIds: string[];
  atypicalIds: string[];
}

export interface Report {
  entrepreneurs: EntrepreneurResult[];
  group: GroupResult;
  atypicalThresholdPercent: number;
}
