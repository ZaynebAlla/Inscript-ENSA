<%@ include file="entete.jspf" %>
<c:if test="${not empty message}"><p class="flash"><c:out value="${message}"/></p></c:if>
<p>Filière : <c:url value="/modules?filiere=GI" var="gi"/><a href="${gi}">GI</a> |
<c:url value="/modules?filiere=GM" var="gm"/><a href="${gm}">GM</a> |
<c:url value="/modules?filiere=toutes" var="all"/><a href="${all}">Toutes</a></p>
<table><tr><th>Code</th><th>Intitulé</th><th>Filière</th><th>Semestre</th><th>Places</th></tr>
<c:forEach items="${modules}" var="m"><tr>
<c:url value="/modules/${m.code}" var="detailUrl"/><td><a href="${detailUrl}"><c:out value="${m.code}"/></a></td>
<td><c:out value="${m.intitule}"/></td><td><c:out value="${m.filiere}"/></td>
<td>S<c:out value="${m.semestre}"/></td>
<td><c:choose><c:when test="${m.complet}">complet</c:when><c:otherwise><c:out value="${m.places}"/></c:otherwise></c:choose></td></tr>
</c:forEach></table><%@ include file="pied.jspf" %>
