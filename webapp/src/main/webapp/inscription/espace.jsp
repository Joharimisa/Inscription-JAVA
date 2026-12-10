<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<title>Mon inscription – Faculté des Sciences, Université d’Antananarivo</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Newsreader:opsz,wght@6..72,400;6..72,500;6..72,600&family=IBM+Plex+Sans:wght@400;500;600&display=swap">
<link rel="stylesheet" href="<c:url value='/css/inscription.css'/>">
</head>
<body>
<jsp:include page="fragments/entete.jsp"/>
<c:if test="${not empty dossier}">
<div class="hero"><div class="w"><jsp:include page="fragments/bandeau.jsp"/></div></div>
</c:if>
<main class="w" style="padding-bottom:3rem">
<details class="mobile-filieres"><summary>Mes filières (${fn:length(entrees)})</summary>
  <jsp:include page="fragments/barre-filieres.jsp"/>
</details>
<div class="grille">
  <aside class="filieres"><jsp:include page="fragments/barre-filieres.jsp"/></aside>
  <section>
    <jsp:include page="fragments/messages.jsp"/>
    <c:choose>
      <c:when test="${empty dossier}">
        <h2>Choisissez une filière</h2>
        <p>Sélectionnez la filière dans laquelle vous souhaitez vous inscrire. Chaque filière possède son propre dossier : vous pourrez le compléter en plusieurs fois et le soumettre quand il sera complet.</p>
        <p class="m">Les filières non admises ne sont visibles qu’à votre première connexion.</p>
      </c:when>
      <c:otherwise>
        <c:url var="uSuivi" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="suivi"/></c:url>
        <c:url var="uInfos" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="informations"/></c:url>
        <c:url var="uPaiement" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="paiement"/></c:url>
        <c:url var="uPieces" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="pieces"/></c:url>
        <nav class="tabs" aria-label="Sections">
          <a href="${uSuivi}" aria-current="${section == 'suivi' ? 'page' : 'false'}">Suivi</a>
          <a href="${uInfos}" aria-current="${section == 'informations' ? 'page' : 'false'}">Informations</a>
          <a href="${uPaiement}" aria-current="${section == 'paiement' ? 'page' : 'false'}">Paiement</a>
          <a href="${uPieces}" aria-current="${section == 'pieces' ? 'page' : 'false'}">Pièces</a>
        </nav>
        <c:choose>
          <c:when test="${section == 'informations'}"><jsp:include page="fragments/onglets/informations.jsp"/></c:when>
          <c:when test="${section == 'paiement'}"><jsp:include page="fragments/onglets/paiement.jsp"/></c:when>
          <c:when test="${section == 'pieces'}"><jsp:include page="fragments/onglets/pieces.jsp"/></c:when>
          <c:otherwise><jsp:include page="fragments/onglets/suivi.jsp"/></c:otherwise>
        </c:choose>
      </c:otherwise>
    </c:choose>
  </section>
</div>
</main>
</body>
</html>
