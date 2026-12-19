<%@ include file="entete.jspf" %>
<c:choose>
  <%-- /admin/inscrits?code=M231 : la liste des inscrits à un module --%>
  <c:when test="${not empty module}">
    <ul>
      <c:forEach var="e" items="${inscrits}">
        <li><c:out value="${e.cne} - ${e.nom} ${e.prenom}"/></li>
      </c:forEach>
    </ul>
    <p>Places restantes : <c:out value="${module.places}"/></p>
  </c:when>
  <%-- /admin/inscrits : le tableau de bord --%>
  <c:otherwise>
    <c:if test="${not empty flash}">
      <p><strong><c:out value="${flash}"/></strong></p>
    </c:if>
    <table border="1" cellpadding="6">
      <tr><th>Module</th><th>Inscrits</th><th>Places restantes</th><th></th></tr>
      <c:forEach var="l" items="${lignes}">
        <tr>
          <td><a href="<c:url value='/admin/inscrits'><c:param name='code' value='${l.module.code}'/></c:url>"><c:out value="${l.module.code}"/></a></td>
          <td><c:out value="${l.inscrits}"/></td>
          <td><c:out value="${l.module.places}"/></td>
          <td>
            <form method="post" action="<c:url value='/admin/modules/supprimer'/>">
              <input type="hidden" name="code" value="<c:out value='${l.module.code}'/>">
              <button>Supprimer</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </table>
    <form method="post" action="<c:url value='/admin/maintenance'/>">
      <p>Maintenance : <c:out value="${maintenance ? 'activée' : 'désactivée'}"/>
         <button><c:out value="${maintenance ? 'Désactiver' : 'Activer'}"/></button></p>
    </form>
  </c:otherwise>
</c:choose>
<%@ include file="pied.jspf" %>
