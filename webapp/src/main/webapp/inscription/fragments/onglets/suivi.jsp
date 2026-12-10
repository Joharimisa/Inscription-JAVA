<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="uInfos" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="informations"/></c:url>
<c:url var="uPieces" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="pieces"/></c:url>
<c:url var="uPaiement" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="paiement"/></c:url>
<h2>Suivi de mon dossier</h2>
<p class="m">Filière : <c:out value="${dossier.mention}"/> · <c:out value="${dossier.parcours}"/></p>
<c:if test="${dossier.soumis}">
  <div class="note ok">Votre dossier a été soumis. Numéro d’inscription : <b><c:out value="${dossier.numeroInscription}"/></b>.
  Il est maintenant en attente de validation par la scolarité.</div>
</c:if>
<div class="rows">
  <div class="row"><div><b>Informations personnelles</b><br>
    <c:choose><c:when test="${etat.infosCompletes}"><span class="bd ok">Complètes</span></c:when><c:otherwise><span class="bd warn">Incomplètes</span></c:otherwise></c:choose>
    <c:choose><c:when test="${etat.infosConfirmees}"><span class="bd ok">Confirmées</span></c:when><c:otherwise><span class="bd neu">Non confirmées</span></c:otherwise></c:choose>
    <c:if test="${not empty etat.champsManquants}"><div class="m">À compléter :
      <c:forEach var="m" items="${etat.champsManquants}" varStatus="st"><c:out value="${m}"/><c:if test="${not st.last}">, </c:if></c:forEach></div></c:if></div>
    <c:if test="${not dossier.soumis}"><a class="btn s" href="${uInfos}">Ouvrir</a></c:if></div>
  <div class="row"><div><b>Paiement des droits</b><br><span class="bd neu">Vérifié par la scolarité</span>
    <div class="m">Affichage seulement : le paiement n’est pas géré dans ce formulaire.</div></div>
    <a class="btn s" href="${uPaiement}">Voir</a></div>
  <div class="row"><div><b>Pièces justificatives</b><br>
    <c:choose><c:when test="${etat.piecesCompletes}"><span class="bd ok">Complètes</span></c:when><c:otherwise><span class="bd warn">Incomplètes</span></c:otherwise></c:choose>
    <span class="m"><c:out value="${etat.piecesDeposees}"/> sur <c:out value="${etat.piecesRequises}"/> pièces obligatoires déposées</span>
    <c:if test="${not empty etat.piecesManquantes}"><div class="m">Manquantes :
      <c:forEach var="m" items="${etat.piecesManquantes}" varStatus="st"><c:out value="${m}"/><c:if test="${not st.last}">, </c:if></c:forEach></div></c:if></div>
    <c:if test="${not dossier.soumis}"><a class="btn s" href="${uPieces}">Ouvrir</a></c:if></div>
</div>
<c:if test="${not dossier.soumis}">
<div class="sec">
  <h3>Soumission du dossier</h3>
  <c:choose>
    <c:when test="${etat.complet}">
      <p>Votre dossier est complet. Après la soumission, vous ne pourrez plus le modifier.</p>
      <form method="post" action="<c:url value='/inscription/espace/soumission'/>">
        <input type="hidden" name="csrf" value="<c:out value='${csrf}'/>">
        <input type="hidden" name="filiere" value="<c:out value='${cle}'/>">
        <div class="bar"><input type="checkbox" id="cert" name="certifie" required>
          <label for="cert" style="margin:0;font-weight:400">Je certifie que les informations et les pièces transmises sont exactes.</label></div>
        <button class="p" style="margin-top:1rem">Soumettre mon dossier</button>
      </form>
    </c:when>
    <c:otherwise>
      <p>La soumission est disponible quand les informations sont complètes et confirmées, et que toutes les pièces obligatoires sont déposées. Vous pouvez quitter et reprendre plus tard : tout est conservé dans votre espace.</p>
      <button class="p" disabled>Soumettre mon dossier</button>
    </c:otherwise>
  </c:choose>
</div>
</c:if>
