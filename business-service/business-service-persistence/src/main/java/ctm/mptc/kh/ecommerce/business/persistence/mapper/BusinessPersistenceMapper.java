package ctm.mptc.kh.ecommerce.business.persistence.mapper;

import ctm.mptc.kh.ecommerce.business.domain.entity.Business;
import ctm.mptc.kh.ecommerce.business.domain.entity.OrderDetail;
import ctm.mptc.kh.ecommerce.business.domain.entity.Product;
import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessEntity;
import ctm.mptc.kh.ecommerce.domain.valueobject.BusinessId;
import ctm.mptc.kh.ecommerce.domain.valueobject.Money;
import ctm.mptc.kh.ecommerce.domain.valueobject.ProductId;
import ctm.mptc.kh.ecommerce.persistence.exception.BusinessPersistenceException;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface BusinessPersistenceMapper {
    default List<UUID> businessToBusinessProducts(Business business) {
        return business.getOrderDetail().getProducts().stream().map(product -> product.getId().value()).toList();
    }

    default Product businessEntityToProduct(BusinessEntity entity) {
        return Product.builder()
                .id(new ProductId(entity.getProductId()))
                .name(entity.getProductName())
                .price(new Money(entity.getProductPrice()))
                .quantity(entity.getProductQuantity() != null ? entity.getProductQuantity() : 0)
                .available(Boolean.TRUE.equals(entity.getProductAvailable()))
                .build();
    }

    default Business businessEntityToBusiness(List<BusinessEntity> businessEntities) {
        BusinessEntity businessEntity = businessEntities.stream().findFirst()
                .orElseThrow(() -> new BusinessPersistenceException("Business could not be found"));

        List<Product> products = businessEntities.stream()
                .map(this::businessEntityToProduct)
                .toList();

        return Business.builder()
                .id(new BusinessId(businessEntity.getBusinessId()))
                .active(Boolean.TRUE.equals(businessEntity.getBusinessActive()))
                .orderDetail(OrderDetail.builder().products(products).build())
                .build();
    }
}
