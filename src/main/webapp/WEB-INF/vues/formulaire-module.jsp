<%@ include file="entete.jspf" %>
<c:if test="${not empty erreurs}">
  <p style="color:red">Le formulaire contient <c:out value="${erreurs.size()}"/> erreur(s).</p>
</c:if>
<form method="post" action="<c:url value='/admin/modules/nouveau'/>">
  <p>Code : <input name="code" value="<c:out value='${param.code}'/>">
    <c:if test="${not empty erreurs.code}"><span style="color:red"><c:out value="${erreurs.code}"/></span></c:if></p>
  <p>Intitulé : <input name="intitule" value="<c:out value='${param.intitule}'/>">
    <c:if test="${not empty erreurs.intitule}"><span style="color:red"><c:out value="${erreurs.intitule}"/></span></c:if></p>
  <p>Filière (GI ou GM) : <input name="filiere" value="<c:out value='${param.filiere}'/>">
    <c:if test="${not empty erreurs.filiere}"><span style="color:red"><c:out value="${erreurs.filiere}"/></span></c:if></p>
  <p>Semestre : <input name="semestre" value="<c:out value='${param.semestre}'/>">
    <c:if test="${not empty erreurs.semestre}"><span style="color:red"><c:out value="${erreurs.semestre}"/></span></c:if></p>
  <p>Places : <input name="places" value="<c:out value='${param.places}'/>">
    <c:if test="${not empty erreurs.places}"><span style="color:red"><c:out value="${erreurs.places}"/></span></c:if></p>
  <p><button>Créer</button></p>
</form>
<%@ include file="pied.jspf" %>
