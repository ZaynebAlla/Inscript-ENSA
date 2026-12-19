<%@ include file="entete.jspf" %>
<ul><li>Filière : <c:out value="${module.filiere}"/></li>
<li>Semestre : S<c:out value="${module.semestre}"/></li>
<li>Places restantes : <c:out value="${module.places}"/></li></ul>
<c:if test="${pageContext.request.isUserInRole('etudiant') and not module.complet}">
<c:url value="/etudiant/panier" var="panierUrl"/>
<form method="post" action="${panierUrl}"><input type="hidden" name="action" value="ajouter"/>
<input type="hidden" name="code" value="<c:out value='${module.code}'/>"/>
<button>Ajouter au panier</button></form></c:if>
<c:url value="/modules" var="catalogueUrl"/><p><a href="${catalogueUrl}">Retour au catalogue</a></p>
<%@ include file="pied.jspf" %>
