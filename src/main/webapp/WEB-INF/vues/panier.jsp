<%@ include file="entete.jspf" %>
<c:if test="${not empty flash}"><p class="flash"><c:out value="${flash}"/></p></c:if>
<c:url value="/etudiant/panier" var="url"/>
<c:choose><c:when test="${empty modules}"><p>Panier vide.</p></c:when><c:otherwise>
<ul><c:forEach items="${modules}" var="m"><li><c:out value="${m.code}"/> — <c:out value="${m.intitule}"/>
<form method="post" action="${url}" class="inline"><input type="hidden" name="action" value="retirer"/>
<input type="hidden" name="code" value="<c:out value='${m.code}'/>"/><button>Retirer</button></form></li></c:forEach></ul>
<form method="post" action="${url}"><input type="hidden" name="action" value="valider"/><button>Valider mes inscriptions</button></form>
</c:otherwise></c:choose><%@ include file="pied.jspf" %>
