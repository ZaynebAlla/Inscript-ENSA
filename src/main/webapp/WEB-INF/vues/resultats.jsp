<%@ include file="entete.jspf" %>
<p>Résultats pour « <c:out value="${q}"/> » :</p><ul>
<c:forEach items="${modules}" var="m"><c:url value="/modules/${m.code}" var="url"/>
<li><a href="${url}"><c:out value="${m.code}"/> — <c:out value="${m.intitule}"/></a></li></c:forEach>
</ul><%@ include file="pied.jspf" %>
