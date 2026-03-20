export interface Privilege {
  module: string,
  description: string,
  route: string,
  isReadable: boolean;
  isCreatable: boolean;
  isUpdatable: boolean;
  isDeletable: boolean;
}