package mss.kanban.notificationservice.domain.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mss.kanban.notificationservice.domain.vo.NotificationPreferenceId;

@Getter
@Setter
@NoArgsConstructor
public class NotificationPreference {

    private NotificationPreferenceId id;
    private boolean inAppEnabled = true;
    private boolean emailEnabled = true;
    private boolean pushEnabled = false;
}
