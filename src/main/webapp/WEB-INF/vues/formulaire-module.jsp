<%@ include file="entete.jspf" %>
<c:if test="${not empty erreurs}"><p class="erreur">Le formulaire contient des erreurs.</p></c:if>
<c:url value="/admin/modules/nouveau" var="url"/><form method="post" action="${url}">
<p>Code : <input name="code" value="<c:out value='${param.code}'/>"/> <span class="erreur"><c:out value="${erreurs.code}"/></span></p>
<p>Intitulé : <input name="intitule" value="<c:out value='${param.intitule}'/>"/> <span class="erreur"><c:out value="${erreurs.intitule}"/></span></p>
<p>Filière (GI ou GM) : <input name="filiere" value="<c:out value='${param.filiere}'/>"/> <span class="erreur"><c:out value="${erreurs.filiere}"/></span></p>
<p>Semestre : <input name="semestre" type="number" value="<c:out value='${param.semestre}'/>"/> <span class="erreur"><c:out value="${erreurs.semestre}"/></span></p>
<p>Places : <input name="places" type="number" value="<c:out value='${param.places}'/>"/> <span class="erreur"><c:out value="${erreurs.places}"/></span></p>
<button>Créer</button></form><%@ include file="pied.jspf" %>
