package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.example.aitravelplanner_v01.entity.Review;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting {@link Review} entities to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface ReviewMapper {

    @Mapping(target = "destinationId", source = "destination.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", expression = "java(resolveFullName(review))")
    @Mapping(target = "userAvatarUrl", source = "user.avatarUrl")
    ReviewResponse toReviewResponse(Review review);

    List<ReviewResponse> toReviewResponseList(List<Review> reviews);

    default String resolveFullName(Review review) {
        if (review == null || review.getUser() == null) {
            return null;
        }
        String first = review.getUser().getFirstName() != null ? review.getUser().getFirstName() : "";
        String last = review.getUser().getLastName() != null ? review.getUser().getLastName() : "";
        return (first + " " + last).trim();
    }
}
