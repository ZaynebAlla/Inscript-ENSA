<%@ include file="entete.jspf" %>
<c:if test="${not empty flash}"><p class="flash"><c:out value="${flash}"/></p></c:if>
<h2><c:out value="${etudiant.prenom}"/> <c:out value="${etudiant.nom}"/> — <c:out value="${etudiant.cne}"/></h2>
<p>Filière : <c:out value="${etudiant.filiere}"/> — <c:out value="${taillePanier}"/> module(s) dans le panier.</p>
<h3>Inscriptions</h3><ul><c:forEach items="${inscriptions}" var="i"><li>
<c:out value="${i.module.code}"/> — <c:out value="${i.module.intitule}"/> (S<c:out value="${i.module.semestre}"/>)
</li></c:forEach></ul>
<h3>Inscription à tout un semestre (R4)</h3>
<c:url value="/etudiant/semestre" var="url"/><form method="post" action="${url}">
<input type="number" min="1" max="10" name="semestre" value="3" required/><button>S'inscrire au semestre</button></form>
<p>Étudiants connectés : <c:out value="${connectes}"/> ; Session : <c:out value="${pageContext.session.id}"/></p>
<%@ include file="pied.jspf" %>
