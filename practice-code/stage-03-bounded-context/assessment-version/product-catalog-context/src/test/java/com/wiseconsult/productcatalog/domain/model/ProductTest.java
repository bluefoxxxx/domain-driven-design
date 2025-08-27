package com.wiseconsult.productcatalog.domain.model;

import com.wiseconsult.shared.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

/**
 * Product聚合根测试用例
 * 
 * 这个测试类演示了如何测试DDD聚合根的各个方面：
 * 1. 聚合创建和初始化
 * 2. 业务规则验证
 * 3. 状态转换测试
 * 4. 聚合内实体管理
 * 5. 业务方法测试
 * 
 * 重点关注：
 * - 测试聚合的业务不变性
 * - 验证业务规则的正确执行  
 * - 确保状态转换的合法性
 * - 测试聚合边界的维护
 */
@DisplayName("Product聚合根测试")
class ProductTest {

    private ProductName productName;
    private Category category;
    private String description;
    private String createdBy;

    @BeforeEach
    void setUp() {
        productName = new ProductName("iPhone 15 Pro");
        category = new Category("电子产品", "智能手机");
        description = "苹果公司最新旗舰智能手机";
        createdBy = "product_manager_001";
    }

    @Test
    @DisplayName("应该能够创建有效的产品")
    void shouldCreateValidProduct() {
        // When
        Product product = Product.create(productName, description, category, createdBy);
        
        // Then
        assertNotNull(product);
        assertNotNull(product.getId());
        assertEquals(productName, product.getName());
        assertEquals(description, product.getDescription());
        assertEquals(category, product.getCategory());
        assertEquals(ProductStatus.DRAFT, product.getStatus());
        assertNotNull(product.getCreatedAt());
        assertEquals(createdBy, product.getCreatedBy());
        assertTrue(product.getSkus().isEmpty());
        assertTrue(product.getSearchTags().isEmpty());
    }

    @Test
    @DisplayName("创建产品时应该验证必要参数")
    void shouldValidateRequiredParametersWhenCreating() {
        // When & Then - 产品名称为空
        IllegalArgumentException nameException = assertThrows(IllegalArgumentException.class,
            () -> Product.create(null, description, category, createdBy));
        assertTrue(nameException.getMessage().contains("产品名称不能为空"));

        // When & Then - 描述为空  
        IllegalArgumentException descException = assertThrows(IllegalArgumentException.class,
            () -> Product.create(productName, null, category, createdBy));
        assertTrue(descException.getMessage().contains("产品描述不能为空"));

        // When & Then - 分类为空
        IllegalArgumentException categoryException = assertThrows(IllegalArgumentException.class,
            () -> Product.create(productName, description, null, createdBy));
        assertTrue(categoryException.getMessage().contains("产品分类不能为空"));
    }

    @Test
    @DisplayName("应该能够更新产品基本信息")
    void shouldUpdateBasicInfo() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        ProductName newName = new ProductName("iPhone 15 Pro Max");
        String newDescription = "更大屏幕的iPhone 15 Pro";
        Category newCategory = new Category("电子产品", "高端智能手机");
        String modifiedBy = "product_manager_002";

        // When
        product.updateBasicInfo(newName, newDescription, newCategory, modifiedBy);

        // Then
        assertEquals(newName, product.getName());
        assertEquals(newDescription, product.getDescription());
        assertEquals(newCategory, product.getCategory());
        assertEquals(modifiedBy, product.getLastModifiedBy());
        assertNotNull(product.getLastModifiedAt());
    }

    @Test
    @DisplayName("已发布状态的产品不应该能够更新基本信息")
    void shouldNotUpdateBasicInfoWhenPublished() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSKU("SKU001", "256GB 黑色", Money.cny(new BigDecimal("8999")), new HashMap<>());
        product.addImageUrl("http://example.com/image1.jpg");
        product.publish("publisher_001");

        // When & Then
        ProductName newName = new ProductName("New Name");
        BusinessException exception = assertThrows(BusinessException.class,
            () -> product.updateBasicInfo(newName, "new desc", category, "modifier"));
        
        assertTrue(exception.getMessage().contains("已发布状态的产品不能编辑"));
    }

    @Test
    @DisplayName("应该能够添加SKU")
    void shouldAddSKU() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        String skuCode = "SKU001";
        String skuName = "256GB 黑色";
        Money price = Money.cny(new BigDecimal("8999"));
        Map<String, String> attributes = new HashMap<>();
        attributes.put("颜色", "黑色");
        attributes.put("存储", "256GB");

        // When
        product.addSKU(skuCode, skuName, price, attributes);

        // Then
        assertEquals(1, product.getSkus().size());
        Optional<ProductSKU> sku = product.getSKU(skuCode);
        assertTrue(sku.isPresent());
        assertEquals(skuName, sku.get().getSkuName());
        assertEquals(price, sku.get().getPrice());
    }

    @Test
    @DisplayName("不应该能够添加重复的SKU代码")
    void shouldNotAddDuplicateSKUCode() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        String skuCode = "SKU001";
        product.addSKU(skuCode, "256GB 黑色", Money.cny(new BigDecimal("8999")), new HashMap<>());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> product.addSKU(skuCode, "256GB 白色", Money.cny(new BigDecimal("8999")), new HashMap<>()));
        
        assertTrue(exception.getMessage().contains("SKU代码已存在"));
    }

    @Test
    @DisplayName("应该能够删除SKU")
    void shouldRemoveSKU() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSKU("SKU001", "256GB 黑色", Money.cny(new BigDecimal("8999")), new HashMap<>());
        product.addSKU("SKU002", "512GB 白色", Money.cny(new BigDecimal("9999")), new HashMap<>());

        // When
        product.removeSKU("SKU001");

        // Then
        assertEquals(1, product.getSkus().size());
        assertFalse(product.getSKU("SKU001").isPresent());
        assertTrue(product.getSKU("SKU002").isPresent());
    }

    @Test
    @DisplayName("不应该能够删除最后一个SKU")
    void shouldNotRemoveLastSKU() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSKU("SKU001", "256GB 黑色", Money.cny(new BigDecimal("8999")), new HashMap<>());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> product.removeSKU("SKU001"));
        
        assertTrue(exception.getMessage().contains("产品至少要保留一个SKU"));
    }

    @Test
    @DisplayName("应该能够发布产品")
    void shouldPublishProduct() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSKU("SKU001", "256GB 黑色", Money.cny(new BigDecimal("8999")), new HashMap<>());
        product.addImageUrl("http://example.com/image1.jpg");
        String publishedBy = "publisher_001";

        // When
        product.publish(publishedBy);

        // Then
        assertEquals(ProductStatus.PUBLISHED, product.getStatus());
        assertEquals(publishedBy, product.getLastModifiedBy());
        assertNotNull(product.getLastModifiedAt());
    }

    @Test
    @DisplayName("发布产品前应该验证完整性")
    void shouldValidateRequirementsBeforePublish() {
        // Given - 没有SKU的产品
        Product productWithoutSKU = Product.create(productName, description, category, createdBy);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> productWithoutSKU.publish("publisher"));
        assertTrue(exception.getMessage().contains("至少需要一个SKU"));

        // Given - 没有图片的产品  
        Product productWithoutImage = Product.create(productName, description, category, createdBy);
        productWithoutImage.addSKU("SKU001", "测试SKU", Money.cny(new BigDecimal("100")), new HashMap<>());

        // When & Then
        BusinessException imageException = assertThrows(BusinessException.class,
            () -> productWithoutImage.publish("publisher"));
        assertTrue(imageException.getMessage().contains("至少需要一张图片"));
    }

    @Test
    @DisplayName("应该能够下架产品")
    void shouldUnpublishProduct() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSKU("SKU001", "256GB 黑色", Money.cny(new BigDecimal("8999")), new HashMap<>());
        product.addImageUrl("http://example.com/image1.jpg");
        product.publish("publisher_001");
        
        String reason = "库存不足";
        String operatedBy = "operator_001";

        // When
        product.unpublish(reason, operatedBy);

        // Then
        assertEquals(ProductStatus.UNPUBLISHED, product.getStatus());
        assertEquals(operatedBy, product.getLastModifiedBy());
        assertNotNull(product.getLastModifiedAt());
    }

    @Test
    @DisplayName("应该能够添加搜索标签")
    void shouldAddSearchTag() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);

        // When
        product.addSearchTag("智能手机");
        product.addSearchTag("苹果");
        product.addSearchTag("iPhone");

        // Then
        assertEquals(3, product.getSearchTags().size());
        assertTrue(product.getSearchTags().contains("智能手机"));
        assertTrue(product.getSearchTags().contains("苹果"));
        assertTrue(product.getSearchTags().contains("iPhone"));
    }

    @Test
    @DisplayName("应该能够匹配搜索关键词")
    void shouldMatchSearchKeyword() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSearchTag("智能手机");
        product.addSearchTag("苹果");

        // When & Then
        assertTrue(product.matchesSearchKeyword("iPhone")); // 匹配产品名称
        assertTrue(product.matchesSearchKeyword("苹果"));    // 匹配品牌
        assertTrue(product.matchesSearchKeyword("智能"));    // 匹配搜索标签
        assertTrue(product.matchesSearchKeyword("旗舰"));    // 匹配描述
        assertFalse(product.matchesSearchKeyword("安卓"));   // 不匹配
        assertFalse(product.matchesSearchKeyword(""));      // 空关键词
    }

    @Test
    @DisplayName("应该能够获取默认SKU")
    void shouldGetDefaultSKU() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSKU("SKU001", "256GB 黑色", Money.cny(new BigDecimal("8999")), new HashMap<>());
        product.addSKU("SKU002", "512GB 白色", Money.cny(new BigDecimal("9999")), new HashMap<>());

        // When
        Optional<ProductSKU> defaultSKU = product.getDefaultSKU();

        // Then
        assertTrue(defaultSKU.isPresent());
        assertEquals("SKU001", defaultSKU.get().getSkuCode()); // 第一个SKU应该是默认SKU
    }

    @Test
    @DisplayName("应该能够获取主图片URL")
    void shouldGetPrimaryImageUrl() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addImageUrl("http://example.com/image1.jpg");
        product.addImageUrl("http://example.com/image2.jpg");

        // When
        Optional<String> primaryImageUrl = product.getPrimaryImageUrl();

        // Then
        assertTrue(primaryImageUrl.isPresent());
        assertEquals("http://example.com/image1.jpg", primaryImageUrl.get());
    }

    @Test
    @DisplayName("toString方法应该返回有意义的信息")
    void shouldReturnMeaningfulToString() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);

        // When
        String result = product.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("Product"));
        assertTrue(result.contains(productName.getValue()));
        assertTrue(result.contains(ProductStatus.DRAFT.name()));
    }

    @Test
    @DisplayName("应该能够正确计算浏览次数")
    void shouldIncrementViewCount() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        int initialViewCount = product.getViewCount();

        // When
        product.incrementViewCount();
        product.incrementViewCount();

        // Then
        assertEquals(initialViewCount + 2, product.getViewCount());
    }

    @Test
    @DisplayName("产品状态转换应该遵循业务规则")
    void shouldFollowStatusTransitionRules() {
        // Given
        Product product = Product.create(productName, description, category, createdBy);
        product.addSKU("SKU001", "测试SKU", Money.cny(new BigDecimal("100")), new HashMap<>());
        product.addImageUrl("http://example.com/image1.jpg");

        // 草稿 -> 发布
        product.publish("publisher");
        assertEquals(ProductStatus.PUBLISHED, product.getStatus());

        // 发布 -> 下架
        product.unpublish("测试下架", "operator");
        assertEquals(ProductStatus.UNPUBLISHED, product.getStatus());

        // 下架状态不能直接发布（需要先回到草稿状态）
        BusinessException exception = assertThrows(BusinessException.class,
            () -> product.publish("publisher"));
        assertTrue(exception.getMessage().contains("只有草稿状态的产品可以发布"));
    }
}