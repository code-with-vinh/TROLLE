"use client";

// Route cu -> chuyen ve tab tuong ung tren trang board (single-page tabs).
import { useEffect } from "react";
import { useParams, useRouter } from "next/navigation";

export default function Page() {
  const params = useParams<{ id: string }>();
  const router = useRouter();
  useEffect(() => {
    if (params?.id) router.replace(`/boards/${params.id}?tab=custom-fields`);
  }, [params?.id, router]);
  return null;
}
