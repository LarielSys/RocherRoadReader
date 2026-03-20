import { User } from "./user.interface";

export interface UserAuth {
  token: string;
  refreshToken?: string;
  user:    User;
  type:  string;
}
