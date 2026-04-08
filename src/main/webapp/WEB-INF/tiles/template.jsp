<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-tiles" prefix="tiles"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <title><tiles:getAsString name="title"/></title>
    <link rel="stylesheet" type="text/css"
          href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>
    <tiles:insert attribute="header"/>
    <tiles:insert attribute="content"/>
    <tiles:insert attribute="footer"/>
</body>
</html>
