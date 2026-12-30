# TROLLE

> Đây là bản công khai của một dự án nhóm. Dự án được phát triển trong repo gốc của nhóm
> với khoảng 170 commit, hoàn thành tháng 7/2026. Lịch sử commit không được đưa sang,
> nên repo này chỉ chứa mã nguồn ở phiên bản cuối.

Ứng dụng quản lý công việc theo phương pháp Kanban, xây dựng theo kiến trúc microservices. Nhóm tạo board, chia cột, giao thẻ công việc, trao đổi trong thẻ và nhận thông báo khi có thay đổi liên quan.

## Tính năng

- **Board:** tạo board và cột, mời thành viên bằng mã 6 ký tự hoặc đường dẫn, phân quyền theo vai trò
- **Thẻ công việc:** kéo thả, giao việc, nhãn, checklist, tệp đính kèm, trường tùy chỉnh, theo dõi thẻ, lịch sử thao tác
- **Trao đổi:** bình luận có trả lời theo luồng và @mention
- **Tự động hóa và thống kê:** quy tắc tự động cho board, lịch, biểu đồ
- **Thông báo:** trong ứng dụng và qua email
- **Tài khoản:** xác thực email, đăng nhập Google, xác thực hai lớp, nhật ký hoạt động

## Kiến trúc

```text
                     Trình duyệt (Next.js)
                             │
                             ▼
                    API Gateway :8080 (kiểm tra JWT)
                             │
      ┌─────────────┬────────┴────┬──────────────┬─────────────┐
      ▼             ▼             ▼              ▼             ▼
 user-service  board-service  task-service  notification-  realtime-
    :8081         :8082          :8083      service :8084  service :8085
      │             │             │              ▲             ▲
      ▼             ▼             ▼              │             │
   users_db      boards_db     tasks_db          │             │
                                  │              │             │
                                  └── RabbitMQ ──┴─────────────┘

 Hạ tầng chung: Config Server :8888, Eureka Discovery Server :8761
```

- Mỗi service nghiệp vụ có cơ sở dữ liệu PostgreSQL riêng, schema quản lý bằng Flyway.
- `task-service` phát sự kiện lên RabbitMQ. `notification-service` lưu thông báo và gửi email, `realtime-service` phát lại qua WebSocket (STOMP) cho thành viên của board. Phần này đã có ở backend, giao diện web chưa kết nối.
- Request tới API cần đăng nhập đi qua Gateway. Gateway kiểm tra JWT rồi chuyển danh tính người dùng xuống các service.

## Công nghệ

| Phần | Công nghệ |
|---|---|
| Frontend | Next.js 16, React 19, TypeScript, TanStack Query, Tailwind CSS 4 |
| Backend | Java 21, Spring Boot 3.5, Spring Cloud (Gateway, Config, Eureka), OpenFeign |
| Dữ liệu và message | PostgreSQL 16, RabbitMQ |
| Thời gian thực | WebSocket, STOMP |
| Triển khai | Docker Compose |

## Cấu trúc

```text
infrastructure/   api-gateway, config-server, discovery-server
services/         user, board, task, notification, realtime
shared/           common-web, common-security, common-event
trolle/           Giao diện (Next.js)
```

## Chạy trên máy

Cần có Docker và Node.js 20.

1. Khởi động backend:

   ```bash
   cp .env.example .env
   docker compose up -d --build
   ```

   Lần build đầu mất vài phút. Khi mọi service báo `healthy`, API sẵn sàng tại http://localhost:8080. Email xác thực hiện trong MailHog tại http://localhost:8025.

2. Tạo file `trolle/.env.local`:

   ```properties
   NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
   ```

3. Chạy giao diện tại http://localhost:3000:

   ```bash
   cd trolle
   npm ci
   npm run dev
   ```

Đăng nhập Google và tải tệp lên Cloudinary cần khóa riêng, khai báo trong `.env`. Giao diện cần thêm `NEXT_PUBLIC_GOOGLE_CLIENT_ID` trong `trolle/.env.local`. Khóa JWT trong `.env.example` chỉ dùng để chạy thử, hãy thay khi triển khai thật.
