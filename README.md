UDP Content XO Module:
---------------------

udp-xo-query-extension is a Tridion Sites Unified Delivery Platform (UDP) module that adds a custom GraphQL query for promotions.
It introduces the xoPromotion & xoPage GraphQL type, fetching promotion data from Opensearch instead of the default Tridion Content Broker.

Features:
--------

xoPage:
------
> GraphQL query: xoPage.

> Returns:

	a) Region Name.

	b) Component details. (Return XO Component when XO Enabled)
	
	c) Component Template details. (Return XO Component Template when XO Enabled)

> Connects securely to Opensearch with configurable credentials.

> Integrated with UDP Content Service

xoPromotion:
-----------
> GraphQL query: xoPromotion.

> Returns:

	a) Total hits count.

	b) Promotion details (id, name, index, etc.).

> Connects securely to Opensearch with configurable credentials.

> Integrated with UDP Content Service


Configuration:
-------------

> The module reads connection details from "application.properties" (Content Service) for xoPromotion.
> The module reads connection details from "Discovery Capability" for xoPage.


Installation:
------------

1) Build the module JAR: (udp-xo-query-extension).

	> clean compile package install (Generate jar file)
	
2) Create module package: (udp-xo-query-extension-assembly).

	> clean compile package (Generate zip file)
	
3) Upload the zip file into Tridion addon-service.

4) Restart Content Service.

5) Verify schema in GraphiQL.

Example GraphQL Query:
---------------------

xoPromotion:
------------

		{
		  xoPromotion {
			__typename
			hits {
			  total {
				value
			  }
			  hits {
				source {
				  id
				  name
				}
			  }
			}
		  }
		}
		
Output Example:
--------------


  "data": {
    "xoPromotion": {
      "__typename": "XoPromotions",
      "hits": {
        "total": {
          "value": 7
        },
        "hits": [
          {
            "source": {
              "id": "<promotion_id>",
              "name": "<promotion_name>"
            }
          }
		]
	  }
	}
  }
  
xoPage:
------

{
  xoPage(
    namespaceId: 1
    publicationId: 7
    url: "/index.html"
    contextData: [
      {type: STRING, uri: "taf:claim:visitor:segment", value: "Polycrystalline"}
    ]
  ) {
    containerItems {
      ... on ComponentPresentation {
        regions{
          name
        }
        component {
          title
        }
        componentTemplate {
          title
        }
      }
    }
  }
}

Output Example:
--------------
{
  "data": {
    "xoPage": {
      "containerItems": [
        {
          "regions": [],
          "component": {
            "title": "Polycrystalline interest"
          },
          "componentTemplate": {
            "title": "Hero [SmartTarget:Hero]"
          }
        },
        {
          "regions": [
            {
              "name": "Product Region"
            }
          ],
          "component": {
            "title": "LightSolar CI Offering"
          },
          "componentTemplate": {
            "title": "Product List Item"
          }
        }
		.........
	}
}