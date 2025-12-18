<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="2.0" 
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:custom="http://telus.com/saxon/extensions"
    exclude-result-prefixes="custom">
    
    <xsl:output method="xml" indent="yes"/>
    
    <xsl:template match="/">
        <result>
            <xsl:apply-templates/>
        </result>
    </xsl:template>
    
    <xsl:template match="quantity">
        <quantity>
            <!-- Extract number and unit -->
            <xsl:variable name="number" select="substring-before(., ' ')"/>
            <xsl:variable name="unit" select="substring-after(., ' ')"/>
            
            <!-- Translate the unit -->
            <xsl:variable name="translated-unit" select="custom:translate-term($unit)"/>
            
            <!-- Output translated value -->
            <xsl:value-of select="concat($number, ' ', $translated-unit)"/>
        </quantity>
    </xsl:template>
    
</xsl:stylesheet>
