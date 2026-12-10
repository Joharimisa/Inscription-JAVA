<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="barre-filieres">
  <div class="titre">Mes filières</div>
  <c:forEach var="e" items="${entrees}">
    <c:url var="u" value="/inscription/espace"><c:param name="filiere" value="${e.cle}"/><c:param name="section" value="${section == null ? 'suivi' : section}"/></c:url>
    <c:choose>
      <c:when test="${not e.admise}">
        <span class="filiere neu"><c:out value="${e.libelle}"/><br><span class="bd neu">Non admis(e)</span></span>
      </c:when>
      <c:when test="${e.verrouillee}">
        <span class="filiere neu"><c:out value="${e.libelle}"/><br><span class="bd neu">Verrouillée</span></span>
      </c:when>
      <c:otherwise>
        <a class="filiere ${e.selectionnee ? 'sel' : ''}" href="${u}">
          <c:out value="${e.libelle}"/>
          <c:choose>
            <c:when test="${e.soumise}"><br><span class="bd info">Soumise · <c:out value="${e.numeroInscription}"/></span></c:when>
            <c:otherwise><br><span class="bd ${e.pourcentage == 100 ? 'ok' : 'warn'}">${e.pourcentage} %</span>
              <div class="minipg"><i style="width:${e.pourcentage}%"></i></div></c:otherwise>
          </c:choose>
        </a>
      </c:otherwise>
    </c:choose>
  </c:forEach>
</div>
