<%@ include file="entete.jspf" %>
<c:if test="${not empty flash}">
  <p><strong><c:out value="${flash}"/></strong></p>
</c:if>
<p>CNE <c:out value="${etudiant.cne}"/>, filière <c:out value="${etudiant.filiere}"/></p>
<h2>Inscriptions (<c:out value="${inscriptions.size()}"/>)</h2>
<ul>
  <c:forEach var="m" items="${inscriptions}">
    <li><c:out value="${m.code} - ${m.intitule}"/> (S<c:out value="${m.semestre}"/>)</li>
  </c:forEach>
</ul>
<p>Panier : <c:out value="${taillePanier}"/> module(s).
   Étudiants connectés : <c:out value="${connectes}"/></p>
<p><small>Session <c:out value="${pageContext.session.id}"/>, expire après
   <c:out value="${pageContext.session.maxInactiveInterval}"/> s d'inactivité</small></p>
<%@ include file="pied.jspf" %>
