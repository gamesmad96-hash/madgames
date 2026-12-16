import type {Game} from './types';

// Keep short catalog entries out of search until they have useful, game-specific
// editorial text. Provider imports do not include instructions by default.
export const MIN_INDEXABLE_CATEGORY_GAMES=6;

const GENERIC_INSTRUCTIONS=/^(?:press|click|tap) play\b|^start playing\b/i;

export function isIndexableGame(game:Game):boolean{
  const description=game.description.trim();
  const instructions=game.instructions?.trim()||'';
  return game.provider!=='demo'&&
    description.length>=220&&
    instructions.length>=80&&
    !GENERIC_INSTRUCTIONS.test(instructions);
}
