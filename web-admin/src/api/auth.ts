import http from "./http";

export interface UserProfile {
  id: number;
  username: string;
  realName: string;
  userType: string;
  deptName: string;
  avatarUrl?: string | null;
  roleCodes: string[];
}

export function fetchCurrentUser() {
  return http.get("/auth/me") as Promise<{
    code: number;
    message: string;
    data: UserProfile;
  }>;
}

export function uploadCurrentUserAvatar(file: File) {
  const formData = new FormData();
  formData.append("file", file);

  return http.post("/auth/me/avatar", formData, {
    headers: {
      "Content-Type": "multipart/form-data"
    }
  }) as Promise<{
    code: number;
    message: string;
    data: UserProfile;
  }>;
}

export function resolveUserAvatarUrl(avatarUrl?: string | null) {
  if (!avatarUrl) {
    return null;
  }

  if (/^https?:\/\//i.test(avatarUrl)) {
    return avatarUrl;
  }

  const backendOrigin = import.meta.env.VITE_API_ORIGIN || "http://127.0.0.1:1997";
  return `${backendOrigin}${avatarUrl.startsWith("/") ? avatarUrl : `/${avatarUrl}`}`;
}
