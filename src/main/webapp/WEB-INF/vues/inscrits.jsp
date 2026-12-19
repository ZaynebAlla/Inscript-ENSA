<%@ include file="entete.jspf" %>
<c:if test="${not empty flash}"><p class="flash"><c:out value="${flash}"/></p></c:if>
<c:choose><c:when test="${not empty module}"><h2>Inscrits à <c:out value="${module.code}"/></h2>
<ul><c:forEach items="${inscrits}" var="i"><li>
<c:out value="${i.etudiant.cne}"/> — <c:out value="${i.etudiant.prenom}"/> <c:out value="${i.etudiant.nom}"/></li>
</c:forEach></ul><p>Places restantes : <c:out value="${module.places}"/></p></c:when>
<c:otherwise><table><tr><th>Module</th><th>Inscrits</th><th>Places restantes</th><th>Action</th></tr>
<c:forEach items="${lignes}" var="l"><tr>
<c:url value="/admin/inscrits" var="detail"><c:param name="code" value="${l.module.code}"/></c:url>
<td><a href="${detail}"><c:out value="${l.module.code}"/></a></td><td><c:out value="${l.nombre}"/></td>
<td><c:out value="${l.module.places}"/></td><td><c:url value="/admin/modules/supprimer" var="del"/>
<form method="post" action="${del}"><input type="hidden" name="code" value="<c:out value='${l.module.code}'/>"/>
<button>Supprimer</button></form></td></tr></c:forEach></table>
<c:url value="/admin/maintenance" var="maint"/><form method="post" action="${maint}">
Maintenance : <c:out value="${maintenance ? 'activée' : 'désactivée'}"/> <button>Basculer</button></form>
</c:otherwise></c:choose><%@ include file="pied.jspf" %>
