<%@ include file="entete.jspf" %>
<c:if test="${not empty erreur}"><p class="erreur"><c:out value="${erreur}"/></p></c:if>
<c:url value="/connexion" var="url"/><form method="post" action="${url}">
<p>CNE (ou admin) : <input name="identifiant" required/></p>
<p>Mot de passe : <input name="motDePasse" type="password" required/></p>
<button>Se connecter</button></form><%@ include file="pied.jspf" %>
