package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.NotificationResponse;
import org.example.aitravelplanner_v01.entity.Notification;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting {@link Notification} entities to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface NotificationMapper {

    @Mapping(target = "userId", source = "user.id")
    NotificationResponse toNotificationResponse(Notification notification);

    List<NotificationResponse> toNotificationResponseList(List<Notification> notifications);
}
