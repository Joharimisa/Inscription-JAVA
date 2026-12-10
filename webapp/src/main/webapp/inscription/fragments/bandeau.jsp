<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="bInfos" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="informations"/></c:url>
<c:url var="bPieces" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="pieces"/></c:url>
<c:url var="bSuivi" value="/inscription/espace"><c:param name="filiere" value="${cle}"/><c:param name="section" value="suivi"/></c:url>
<p class="k">Baccalauréat <c:out value="${dossier.numeroBacc}"/> · <c:out value="${dossier.niveau}"/> · <c:out value="${dossier.mention}"/> · <c:out value="${dossier.parcours}"/></p>
<h1><c:out value="${dossier.valeurs['nom']}"/> <c:out value="${dossier.valeurs['prenom']}"/></h1>
<c:choose>
  <c:when test="${dossier.soumis}"><span class="bd info">Dossier soumis · <c:out value="${dossier.numeroInscription}"/></span></c:when>
  <c:when test="${etat.complet}"><span class="bd ok">Dossier complet</span></c:when>
  <c:otherwise><span class="bd warn">Dossier incomplet</span></c:otherwise>
</c:choose>
<c:if test="${not dossier.soumis}">
  <div class="pg"><i style="width:${etat.pourcentage}%"></i></div>
  <p class="k">Dossier rempli à ${etat.pourcentage} %</p>
  <div class="next">
    <c:choose>
      <c:when test="${not etat.infosCompletes}"><b>Complétez vos informations</b><a class="btn p" href="${bInfos}">Compléter</a></c:when>
      <c:when test="${not etat.infosConfirmees}"><b>Confirmez vos informations</b><a class="btn p" href="${bInfos}">Vérifier et confirmer</a></c:when>
      <c:when test="${not etat.piecesCompletes}"><b><c:out value="${etat.piecesRequises - etat.piecesDeposees}"/> pièce(s) obligatoire(s) à déposer</b><a class="btn p" href="${bPieces}">Déposer mes pièces</a></c:when>
      <c:otherwise><b>Tout est prêt : vous pouvez soumettre</b><a class="btn p" href="${bSuivi}">Aller à la soumission</a></c:otherwise>
    </c:choose>
  </div>
</c:if>
