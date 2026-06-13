<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Магазин</title>
</head>
<body>
<h2>Каталог товаров</h2>
<table border="1">
    <tr>
        <th>ID</th><th>Название</th><th>Цена</th><th>На складе</th><th>Действие</th>
    </tr>
    <c:forEach var="entry" items="${applicationScope.catalog}">
        <c:set var="product" value="${entry.value}" />
        <tr>
            <td>${product.id}</td>
            <td>${product.name}</td>
            <td>${product.price}</td>
            <td>
                <c:choose>
                    <c:when test="${product.stock > 0}">
                        ${product.stock}
                    </c:when>
                    <c:otherwise>
                        <strong>Нет в наличии</strong>
                    </c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:if test="${product.stock > 0}">
                    <form action="buy" method="post">
                        <input type="hidden" name="productId" value="${product.id}" />
                        <button type="submit">Добавить в корзину</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
</table>

<hr>

<h2>Ваша корзина</h2>
<c:if test="${empty sessionScope.cart}">
    <p>Корзина пуста.</p>
</c:if>
<c:if test="${not empty sessionScope.cart}">
    <ul>
        <c:forEach var="item" items="${sessionScope.cart}">
            <c:set var="productId" value="${item.key}" />
            <c:set var="quantity" value="${item.value}" />
            <c:set var="product" value="${applicationScope.catalog[productId]}" />
            <li>${product.name} × ${quantity}</li>
        </c:forEach>
    </ul>
</c:if>

</body>
</html>