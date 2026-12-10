<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty flashOk}"><div class="note ok" role="status"><c:out value="${flashOk}"/></div></c:if>
<c:if test="${not empty flashErr}"><div class="note err" role="alert"><c:out value="${flashErr}"/></div></c:if>
