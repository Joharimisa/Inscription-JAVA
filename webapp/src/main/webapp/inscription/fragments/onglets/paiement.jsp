<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<h2>Droits d’inscription</h2>
<p class="m">Cette page est informative. Le paiement n’est ni effectué ni suivi ici : il est vérifié par la scolarité à partir de la quittance que vous déposez dans l’onglet Pièces.</p>
<div class="rows">
  <div class="row"><div><span class="m">Nature des frais</span><br><b>Droits d’inscription</b></div></div>
  <div class="row"><div><span class="m">Montant exigible</span><br><b>À communiquer par la Faculté</b></div></div>
  <div class="row"><div><span class="m">Moyens de paiement acceptés</span><br><b>Caisse ou banque · MVola · Orange Money · Airtel Money</b></div></div>
  <div class="row"><div><span class="m">Statut</span><br><span class="bd neu">Vérifié par la scolarité</span></div></div>
</div>
<div class="sec"><a class="btn p" href="<c:url value='/inscription/espace'><c:param name='filiere' value='${cle}'/><c:param name='section' value='pieces'/></c:url>">Déposer ma quittance</a></div>
