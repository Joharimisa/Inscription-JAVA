<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<h2>Pièces justificatives</h2>
<p class="m">PDF, JPG ou PNG, 5 Mo maximum par pièce. Une pièce déposée reste dans votre espace : vous pouvez en ajouter d’autres plus tard. Elle n’est valide qu’après contrôle par la scolarité.</p>
<c:if test="${dossier.soumis}"><div class="note">Dossier soumis : les pièces ont été transmises avec votre inscription.</div></c:if>
<c:if test="${not dossier.soumis}">
<form method="post" action="<c:url value='/inscription/espace/pieces'/>" style="margin:.9rem 0">
  <input type="hidden" name="csrf" value="<c:out value='${csrf}'/>">
  <input type="hidden" name="filiere" value="<c:out value='${cle}'/>">
  <input type="hidden" name="action" value="sansCin">
  <div class="bar"><input type="checkbox" id="sansCin" name="sansCin" value="on" ${dossier.sansCin ? 'checked' : ''}>
    <label for="sansCin" style="margin:0;font-weight:400">Je n’ai pas encore de CIN</label></div>
  <button class="s" style="margin-top:.5rem">Enregistrer mon choix</button>
</form>
</c:if>
<div class="rows">
<c:forEach var="p" items="${pieces}">
  <div class="row">
    <div><b><c:out value="${p.libelle}"/></b> <span class="m">· <c:out value="${p.requis ? 'obligatoire' : 'facultatif'}"/></span><br>
      <c:choose>
        <c:when test="${p.depose}">
          <span class="bd ok">Déposée</span>
          <span class="m"><c:out value="${p.nomFichier}"/> · <c:out value="${p.tailleKo}"/> Ko · <c:out value="${p.dateDepot}"/></span>
          <c:url var="telecharger" value="/inscription/espace/piece">
            <c:param name="filiere" value="${cle}"/><c:param name="code" value="${p.code}"/>
          </c:url>
          <a href="${telecharger}" target="_blank" rel="noopener" style="margin-left:.4rem">Voir</a>
        </c:when>
        <c:when test="${dossier.soumis}"><span class="bd neu">Transmise</span></c:when>
        <c:otherwise><span class="bd ${p.requis ? 'warn' : 'neu'}">À transmettre</span></c:otherwise>
      </c:choose>
    </div>
    <c:if test="${not dossier.soumis}">
      <form method="post" action="<c:url value='/inscription/espace/pieces'/>" enctype="multipart/form-data" style="flex:1 1 240px;max-width:340px">
        <input type="hidden" name="csrf" value="<c:out value='${csrf}'/>">
        <input type="hidden" name="filiere" value="<c:out value='${cle}'/>">
        <input type="hidden" name="action" value="upload">
        <input type="hidden" name="code" value="<c:out value='${p.code}'/>">
        <label class="m" style="margin:0 0 .2rem" for="f-${p.code}">${p.depose ? 'Remplacer par une nouvelle version' : 'Choisir un fichier'}</label>
        <input type="file" id="f-${p.code}" name="fichier" accept=".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png" required>
        <button class="s" style="margin-top:.4rem">Envoyer</button>
      </form>
    </c:if>
  </div>
</c:forEach>
</div>
