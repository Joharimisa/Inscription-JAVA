<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="action" value="/inscription/connexion"/>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<title>Connexion – Inscription · Université d’Antananarivo</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Newsreader:opsz,wght@6..72,400;6..72,500;6..72,600&family=IBM+Plex+Sans:wght@400;500;600&display=swap">
<link rel="stylesheet" href="<c:url value='/css/inscription.css'/>">
</head>
<body>
<jsp:include page="fragments/entete.jsp"/>
<div class="lg">
  <div class="l">
    <h1>Reprenez votre inscription quand vous voulez.</h1>
    <p style="color:#c9ccd0">Vos informations de préinscription sont déjà enregistrées. Votre espace conserve tout ce que vous faites : vous pouvez compléter votre dossier en plusieurs jours et le soumettre quand il est complet.</p>
    <ol>
      <li>Choisir ma filière</li>
      <li>Vérifier et confirmer mes informations</li>
      <li>Consulter les modalités de paiement</li>
      <li>Déposer mes pièces justificatives</li>
      <li>Soumettre mon dossier complet</li>
    </ol>
  </div>
  <div>
    <h2>Accéder à mon espace</h2>
    <c:if test="${not empty flashErr}"><div class="note err" role="alert"><c:out value="${flashErr}"/></div></c:if>
    <form method="post" action="${action}">
      <input type="hidden" name="csrf" value="<c:out value='${csrf}'/>">
      <fieldset>
        <legend>Niveau d’inscription</legend>
        <label class="rc"><input type="radio" name="niveau" value="L1" required><span><b>Licence 1 (L1)</b><small>Première année de licence</small></span></label>
        <label class="rc"><input type="radio" name="niveau" value="M1"><span><b>Master 1 (M1)</b><small>Avec le détail de votre diplôme de licence</small></span></label>
      </fieldset>
      <label for="bac">Numéro de baccalauréat</label>
      <input id="bac" name="numeroBacc" autocomplete="off" required maxlength="50">
      <button class="p" style="width:100%;margin-top:1.2rem">Ouvrir mon espace</button>
    </form>
  </div>
</div>
</body>
</html>
