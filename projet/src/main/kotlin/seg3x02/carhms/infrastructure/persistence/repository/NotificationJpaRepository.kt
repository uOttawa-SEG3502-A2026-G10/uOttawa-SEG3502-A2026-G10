package seg3x02.carhms.infrastructure.persistence.repository

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import seg3x02.carhms.domain.Email
import seg3x02.carhms.domain.HikeId
import seg3x02.carhms.domain.notifications.DeliveryStatus
import seg3x02.carhms.domain.notifications.Notification
import seg3x02.carhms.domain.notifications.NotificationRepository
import seg3x02.carhms.infrastructure.persistence.entities.NotificationEntity

interface NotificationJpaRepository : CrudRepository<NotificationEntity, String> {
    fun findByHikeIdAndRecipientAndKind(hikeId: String, recipient: String, kind: String): NotificationEntity?
}

@Repository
class JpaNotifications(private val notifications: NotificationJpaRepository) : NotificationRepository {
    override fun find(hikeId: HikeId, recipient: Email, kind: String) =
        notifications.findByHikeIdAndRecipientAndKind(hikeId.value, recipient.value, kind)?.let { entity ->
            Notification(entity.id, hikeId, recipient, kind, entity.subject, entity.body, entity.createdAt).apply {
                when (DeliveryStatus.valueOf(entity.status)) {
                    DeliveryStatus.SENT -> sent()
                    DeliveryStatus.FAILED -> failed(requireNotNull(entity.failure))
                    DeliveryStatus.PENDING -> Unit
                }
            }
        }

    override fun save(notification: Notification) {
        notifications.save(NotificationEntity(notification.id, notification.hikeId.value, notification.recipient.value,
            notification.kind, notification.subject, notification.body, notification.createdAt, notification.status.name,
            notification.failure))
    }
}
