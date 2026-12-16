package org.example.orderservice.mapper;


import com.example.dto.OrderItemResponseDto;
import com.example.dto.OrderRequestDto;
import com.example.dto.OrderResponseDto;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.OrderItem;
import org.example.orderservice.entity.OrderStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring")
/**
 * MapStruct mapper between order entities and generated API DTO types.
 */
public interface OrderMapper {

    /**
     * Converts an order entity to its API response DTO.
     *
     * @param product order entity to convert
     * @return corresponding response DTO
     */
    OrderResponseDto toDto(Order product);

    /**
     * Converts an order creation request to an order entity.
     *
     * @param request order creation request
     * @return corresponding order entity
     */
    @Mapping(target = "id", ignore = true)
    Order toEntity(OrderRequestDto request);


    /**
     * Converts an order-item entity to its API response DTO.
     *
     * @param product order-item entity to convert
     * @return corresponding item response DTO
     */
    OrderItemResponseDto toItemDto(OrderItem product);

    /**
     * Converts a local date-time to an UTC-offset date-time.
     *
     * @param value local date-time, possibly {@code null}
     * @return UTC-offset value or {@code null}
     */
    default OffsetDateTime map(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }

    /**
     * Converts an offset date-time to a local date-time.
     *
     * @param value offset date-time, possibly {@code null}
     * @return local date-time or {@code null}
     */
    default LocalDateTime map(OffsetDateTime value) {
        return value == null ? null : value.toLocalDateTime();
    }

    /**
     * Converts a generated API status enum to the internal order status enum.
     *
     * @param status API status, possibly {@code null}
     * @return internal status or {@code null}
     */
    default OrderStatus mapDtoToEntity(com.example.dto.OrderStatus status) {
        return status == null ? null : OrderStatus.valueOf(status.name());
    }

    /**
     * Converts an internal order status enum to the generated API status enum.
     *
     * @param status internal status, possibly {@code null}
     * @return API status or {@code null}
     */
    default com.example.dto.OrderStatus mapEntityToDto(OrderStatus status) {
        return status == null ? null : com.example.dto.OrderStatus.valueOf(status.name());
    }


}
