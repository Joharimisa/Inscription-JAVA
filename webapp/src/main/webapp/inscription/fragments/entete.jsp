<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="top">
  <div class="brand">Université d’Antananarivo<small>Faculté des Sciences · Inscription administrative</small></div>
  <c:if test="${not empty sessionScope.bac}">
    <form method="post" action="<c:url value='/inscription/deconnexion'/>">
      <input type="hidden" name="csrf" value="<c:out value='${sessionScope.csrf}'/>">
      <button class="s">Quitter</button>
    </form>
  </c:if>
</header>
