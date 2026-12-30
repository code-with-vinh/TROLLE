import { useQuery } from '@tanstack/react-query';
import { getCurrentUser } from '@/lib/api/users';
import { getAccessToken } from '@/lib/api/auth-storage';

export function useCurrentUser() {
  const token = typeof window !== 'undefined' ? getAccessToken() : null;
  const isAuth = !!token;

  const { data: user = null, isLoading, error } = useQuery({
    queryKey: ['users', 'me'],
    queryFn: getCurrentUser,
    enabled: isAuth,
  });

  return {
    user,
    loading: isLoading && isAuth,
    error: error instanceof Error ? error.message : null,
  };
}
