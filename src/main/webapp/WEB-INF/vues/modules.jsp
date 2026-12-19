<%@ include file="entete.jspf" %>
<c:if test="${not empty message}">
  <p><strong><c:out value="${message}"/></strong></p>
</c:if>
<p>Filière :
  <a href="<c:url value='/modules'><c:param name='filiere' value='GI'/></c:url>">GI</a> |
  <a href="<c:url value='/modules'><c:param name='filiere' value='GM'/></c:url>">GM</a> |
  <a href="<c:url value='/modules'><c:param name='filiere' value='toutes'/></c:url>">toutes</a>
</p>
<table border="1" cellpadding="6">
  <tr><th>Code</th><th>Intitulé</th><th>Filière</th><th>Semestre</th><th>Places</th></tr>
  <c:forEach var="m" items="${modules}">
    <tr>
      <td><a href="<c:url value='/modules/${m.code}'/>"><c:out value="${m.code}"/></a></td>
      <td><c:out value="${m.intitule}"/></td>
      <td><c:out value="${m.filiere}"/></td>
      <td>S<c:out value="${m.semestre}"/></td>
      <td><c:choose>
            <c:when test="${m.complet}">complet</c:when>
            <c:otherwise><c:out value="${m.places}"/></c:otherwise>
          </c:choose></td>
    </tr>
  </c:forEach>
</table>
<%@ include file="pied.jspf" %>
