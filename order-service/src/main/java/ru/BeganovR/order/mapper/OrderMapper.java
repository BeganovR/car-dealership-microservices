package ru.BeganovR.order.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.BeganovR.order.domain.AbstractOrder;
import ru.BeganovR.order.domain.StockOrder;
import ru.BeganovR.order.dto.OrderDTO;

@Mapper(componentModel = "spring", imports = StockOrder.class)
public interface OrderMapper {

    @Mapping(source = "client.id", target = "clientId")
    @Mapping(source = "manager.id", target = "managerId")
    @Mapping(target = "orderType",
            expression = "java(order instanceof StockOrder ? \"STOCK\" : \"CUSTOM\")")
    @Mapping(target = "orderStatus", expression = "java(order.getOrderStatus().name())")
    OrderDTO toDTO(AbstractOrder order);
}
