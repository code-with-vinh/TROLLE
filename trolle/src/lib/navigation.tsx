"use client";

import NextLink from "next/link";
import { useParams as useNextParams, usePathname, useRouter, useSearchParams as useNextSearchParams } from "next/navigation";
import type { ComponentProps, ReactNode } from "react";

type LinkProps = Omit<ComponentProps<typeof NextLink>, "href"> & {
  to: ComponentProps<typeof NextLink>["href"];
};

type NavLinkProps = Omit<LinkProps, "className"> & {
  end?: boolean;
  className?: string | ((state: { isActive: boolean }) => string);
};

export function Link({ to, ...props }: LinkProps) {
  return <NextLink href={to} {...props} />;
}

export function NavLink({ to, end = false, className, ...props }: NavLinkProps) {
  const pathname = usePathname();
  const href = typeof to === "string" ? to : to.pathname ?? "/";
  const isActive = end ? pathname === href : pathname === href || pathname.startsWith(`${href}/`);
  const resolvedClassName = typeof className === "function" ? className({ isActive }) : className;

  return <NextLink href={to} className={resolvedClassName} {...props} />;
}

export function useNavigate() {
  const router = useRouter();

  return (to: string | number) => {
    if (typeof to === "number") {
      router.back();
      return;
    }

    router.push(to);
  };
}

export function useParams() {
  return useNextParams();
}

export function useSearchParams(): [URLSearchParams, (params: URLSearchParams | Record<string, string>) => void] {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useNextSearchParams();
  const current = new URLSearchParams(searchParams.toString());

  const setSearchParams = (params: URLSearchParams | Record<string, string>) => {
    const nextParams = params instanceof URLSearchParams ? params : new URLSearchParams(params);
    const query = nextParams.toString();
    router.replace(query ? `${pathname}?${query}` : pathname);
  };

  return [current, setSearchParams];
}

export function Outlet({ children }: { children?: ReactNode }) {
  return <>{children}</>;
}
