<?xml version="1.0" encoding="utf-8"?>
<!--
 $Id: faq.xsl,v 1.1 2004/11/23 03:55:22 jpanico Exp $

 Pixory - the personal image server
 Copyright 2004-2005 Joe Panico

 This program is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License, version 2, as 
 published by the Free Software Foundation.

 This program is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with this program; if not, write to the Free Software
 Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
-->

<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version='1.0'>
                
    <xsl:output method="html" indent="yes" version="4.0"/>  
                  
    <xsl:template match="article">
        <xsl:text disable-output-escaping="yes">
                <![CDATA[
                    <!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.0 Transitional//EN">
                ]]>
        </xsl:text>
        
        <html>
            <head>
                <title> 
                    <xsl:value-of select="articleinfo/title"/> 
                    <xsl:value-of select="articleinfo/version"/> 
                </title>
                <link rel="stylesheet" href="pixory.css" type="text/css"/>
            </head>
            
            <body class="main_body" >
            	
            <table id="main_table">
				<tr>
					<td id="content_pane">
            
                <div class="section" style=" margin-top: 0">
                        <span class="heading"><xsl:value-of select="articleinfo/title"/></span><br/>
                                     <xsl:value-of select="articleinfo/version"/><br/>
                                     <xsl:value-of select="articleinfo/date"/>
                </div>
                
                <xsl:for-each select="qandadiv">
                    <div class="qanda_toc_div">
                    <p><a href="#{generate-id(title)}" class="small_heading">
                    <xsl:value-of select="title"/></a></p>
                    
                    <ul>
                    <xsl:for-each select="qandaentry">
                        <li><a href="#{generate-id(question)}">
                        <xsl:value-of select="question"/></a> </li>
                    </xsl:for-each>
                    </ul>
                    </div>
                </xsl:for-each>
                
                <div style="margin: 40px 0px 40px 0px;">
                    <xsl:apply-templates/>   
                </div>             
                
 			</td>
			
			<td id="ad_pane">
				<!-- google adsense -->
				<script type="text/javascript">
				google_ad_client = "pub-0781925560393433";
				google_ad_width = 120;
				google_ad_height = 600;
				google_ad_format = "120x600_as";
				google_ad_channel ="";
				google_page_url = document.location;
				google_color_border = "336699";
				google_color_bg = "FFFFFF";
				google_color_link = "0000FF";
				google_color_url = "008000";
				google_color_text = "000000";
				</script>
				<script type="text/javascript"
				  src="http://pagead2.googlesyndication.com/pagead/show_ads.js">
				</script>			
			</td>
		</tr>
	</table> <!-- main_table -->
                
             </body>
        </html>
        
    </xsl:template>
    
    <xsl:template match="articleinfo"/>
    
    <xsl:template match="qandadiv">
        <div class="qanda_body_div">
        <p><a name="{generate-id(title)}" class="small_heading">
        <xsl:value-of select="title"/></a></p>
        
			<div>
			<xsl:for-each select="qandaentry">
				<p><strong><a name="{generate-id(question)}">
				<xsl:apply-templates select="question"/></a></strong></p>
				<div class="dent">
					<xsl:apply-templates select="answer"/>
				</div>
			</xsl:for-each>
			</div>
        </div>
    </xsl:template>
    
    <xsl:template match="html">
        <xsl:copy-of select="*" />
    </xsl:template>
    
    <xsl:template match="strong">
        <strong><xsl:value-of select="."/></strong>
    </xsl:template>
    
    <xsl:template match="emphasize">
        <em><xsl:value-of select="."/></em>
    </xsl:template>
    
</xsl:stylesheet>
 