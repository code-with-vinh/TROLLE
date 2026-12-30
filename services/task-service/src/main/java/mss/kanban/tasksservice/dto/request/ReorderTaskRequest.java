package mss.kanban.tasksservice.dto.request;

/**
 * Sap xep lai task trong cung mot cot.
 *
 * Cach dung khuyen nghi la gui previousTaskId/nextTaskId - id cua hai card nam ke
 * hai ben vi tri tha (moi cai co the bo trong khi tha o dau hoac cuoi cot) - de
 * server tu tinh rank. Truong position chi giu lai de tuong thich nguoc voi client cu.
 */
public record ReorderTaskRequest(
        String position,
        String previousTaskId,
        String nextTaskId
) {
}
