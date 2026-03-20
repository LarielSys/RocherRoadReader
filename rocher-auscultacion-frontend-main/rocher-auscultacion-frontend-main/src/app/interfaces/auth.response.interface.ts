import { UserAuth } from "./user.auth.interface";

export interface AuthResponse {
    token: string;
    user:  UserAuth;
    
}

export interface UserVerifyResponse {
    status: string;
    role:  string;
    username: string;
    
}

