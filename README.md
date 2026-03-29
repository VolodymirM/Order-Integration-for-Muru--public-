This is a public version of the integration that does not include API credentials.

The main aim of this integration is to provide end-to-end communication between Netvisor (accounting service) and Posti (Finnish postal service) via API requests.
The functionality of the integration includes transferring purchase and sales order data (such as order date, time, address, ordered item types, amounts, etc.)
from the accounting service to the postal service, as well as transferring order confirmations from the postal service back to the accounting service.

List of made commits:
Commits on Nov 11, 2025
application.properties file added to dockerfile.
VolodymirM
VolodymirM
committed
on Nov 11, 2025
Scheduling enabled in Main class.
VolodymirM
VolodymirM
committed
on Nov 11, 2025
Commits on Nov 10, 2025
Application class plased to a package.
VolodymirM
VolodymirM
committed
on Nov 10, 2025
Dockerfile for deployment was added.
VolodymirM
VolodymirM
committed
on Nov 10, 2025
More effective UOM, LotNumber and BBD adjusting in Product class.
VolodymirM
VolodymirM
committed
on Nov 10, 2025
UI indication of integration's running.
VolodymirM
VolodymirM
committed
on Nov 10, 2025
Little production changes (connecting integration to the actual API's).
VolodymirM
VolodymirM
committed
on Nov 10, 2025
Commits on Nov 4, 2025
Connection checks before integration's start added.
VolodymirM
VolodymirM
committed
on Nov 4, 2025
Commits on Oct 26, 2025
UOM conversion of product's weight.
VolodymirM
VolodymirM
committed
on Oct 26, 2025
Corrections of Purchase Order's statuses.
VolodymirM
VolodymirM
committed
on Oct 26, 2025
Commits on Oct 21, 2025
Little changes for Data Transfer Services.
VolodymirM
VolodymirM
committed
on Oct 21, 2025
"Application" class created, the integration was structured properly
VolodymirM
VolodymirM
committed
on Oct 21, 2025
Data Transfer Services were implemented.
VolodymirM
VolodymirM
committed
on Oct 21, 2025
Commits on Oct 20, 2025
Email notifications for Sales Orders implemented properly.
VolodymirM
VolodymirM
committed
on Oct 20, 2025
SalesOrderConfirm class implemented properly.
VolodymirM
VolodymirM
committed
on Oct 20, 2025
Commits on Oct 19, 2025
Basic SalesOrderConfirmation class implementation.
VolodymirM
VolodymirM
committed
on Oct 19, 2025
Commits on Oct 14, 2025
An issue of accessing Netvisor system via API was fixed (appeared after Netvisor moved to AWS). A default contact person function for SalesOrder class was added (for cases when contact person is un…
VolodymirM
VolodymirM
committed
on Oct 14, 2025
Commits on Oct 6, 2025
The project is structured better, different delivery methods' handling added to SalesOrder class.
VolodymirM
VolodymirM
committed
on Oct 6, 2025
Commits on Sep 28, 2025
Purchase order partial delivery and over delivery were implemented properly.
VolodymirM
VolodymirM
committed
on Sep 28, 2025
Commits on Sep 24, 2025
Delivery information for a purchase order is being transfered to Netvisor.
VolodymirM
VolodymirM
committed
on Sep 24, 2025
Commits on Sep 23, 2025
Partial delivery is fixed.
VolodymirM
VolodymirM
committed
on Sep 23, 2025
Partial deliver of a purchase order is partly fixed.
VolodymirM
VolodymirM
committed
on Sep 23, 2025
Basic purchase order confirmation's transfering logic was implemented.
VolodymirM
VolodymirM
committed
on Sep 23, 2025
Commits on Sep 21, 2025
A full/partial delivery detection added to PurchaseOrderConfirmation class.
VolodymirM
VolodymirM
committed
on Sep 21, 2025
Commits on Sep 19, 2025
A data extraction from XML was implemented to a PurchaseOrderConfirm class.
VolodymirM
VolodymirM
committed
on Sep 19, 2025
A class that receives a purchase orders confirmation XML from Posti was created.
VolodymirM
VolodymirM
committed
on Sep 19, 2025
Commits on Sep 15, 2025
Alternate UOM added to a product class.
VolodymirM
VolodymirM
committed
on Sep 15, 2025
CustomerLinePONo value in SalesOrder class was fixed.
VolodymirM
VolodymirM
committed
on Sep 15, 2025
Commits on Sep 13, 2025
Classes for Posti dataunits were created. A notification email displays a sales order's number now.
VolodymirM
VolodymirM
committed
on Sep 13, 2025
Commits on Sep 9, 2025
Requests' encoding issues fixed.
VolodymirM
VolodymirM
committed
on Sep 9, 2025
Commits on Sep 6, 2025
BBD corrections in the Product class.
VolodymirM
VolodymirM
committed
on Sep 6, 2025
Corrections in PurchaseOrder class.
VolodymirM
VolodymirM
committed
on Sep 6, 2025
Few more necessary fields of SalesOrder class were added (required for succesfull orders' processing in Posti system).
VolodymirM
VolodymirM
committed
on Sep 6, 2025
Commits on Sep 4, 2025
Remaining elements for sales orders to be added were marked.
VolodymirM
VolodymirM
committed
on Sep 4, 2025
Commits on Sep 1, 2025
An EmailConfig class added as well as better text for notifications.
VolodymirM
VolodymirM
Commits on Sep 1, 2025
Basic email notification functionality.
VolodymirM
VolodymirM
committed
on Sep 1, 2025
Commits on Aug 30, 2025
Little corrections of a Posti XML request in the SalesOrder class.
VolodymirM
VolodymirM
committed
on Aug 30, 2025
Commits on Aug 29, 2025
BBD-functionality for a Product class partly implemented.
VolodymirM
VolodymirM
committed
on Aug 29, 2025
Commits on Aug 28, 2025
A SalesOrderController class was added.
VolodymirM
VolodymirM
committed
on Aug 28, 2025
A PurchaseOrderController class for detecting purchase orders that has to be sent from Netvisor to Posti system was added. Little changes in a Controller abstract class.
VolodymirM
VolodymirM
committed
on Aug 28, 2025
A Controller abstract class was extracted from a ProductController.
VolodymirM
VolodymirM
committed
on Aug 28, 2025
Little changes in Netvisor and Posti requests' classes.
VolodymirM
VolodymirM
committed
on Aug 28, 2025
Commits on Aug 26, 2025
A ProductController class that detects, what products should be transfered from Netvisor to Posti, was added.
VolodymirM
VolodymirM
committed
on Aug 26, 2025
A class for sending sales orders from Netvisor to Posti was created. Little changes to Netvisor data units' classes adjusted.
VolodymirM
VolodymirM
committed
on Aug 26, 2025
A class for that converts PurchaseOrder data to an xml file for Posti API was created
VolodymirM
VolodymirM
committed
on Aug 26, 2025
Commits on Aug 25, 2025
A class for sending products to Posti was created.
VolodymirM
VolodymirM
committed
on Aug 25, 2025
A Product class created, converting product data to Posti xml-request implemented.
VolodymirM
VolodymirM
committed
on Aug 25, 2025
Commits on Aug 24, 2025
SalesOrderConfirmation request class for Posti API added.
VolodymirM
VolodymirM
committed
on Aug 24, 2025
Additional requests for Netvisor API were created.
VolodymirM
VolodymirM
committed
on Aug 24, 2025
Commits on Aug 23, 2025
In PostiRequest class - Spring Web framework changed to Apache for working with ISO-8859-1
VolodymirM
VolodymirM
committed
on Aug 23, 2025
Commits on Aug 22, 2025
Sales order API requests added
VolodymirM
VolodymirM
committed
on Aug 22, 2025
Commits on Aug 17, 2025
Changing a delivery status tested
VolodymirM
VolodymirM
committed
on Aug 17, 2025
Commits on Aug 16, 2025
A method that allows to get a sales order list from Netvisor was added
VolodymirM
VolodymirM
committed
on Aug 16, 2025
Commits on Aug 12, 2025
Logic of POST requests for Posti API was implemented
VolodymirM
VolodymirM
committed
on Aug 12, 2025
Commits on Aug 11, 2025
Posti API basic request class created
VolodymirM
VolodymirM
committed
on Aug 11, 2025
Commits on Aug 10, 2025
Test for ExtendedProductList class
VolodymirM
VolodymirM
committed
on Aug 10, 2025
Different Netvisor API request classes were created
VolodymirM
VolodymirM
committed
on Aug 10, 2025
A Netvisor API base request class was created
VolodymirM
VolodymirM
committed
on Aug 10, 2025
A class that provides configuration settings was created and tested
VolodymirM
VolodymirM
committed
on Aug 10, 2025
Commits on Aug 9, 2025
APIs' configuration classes were created
VolodymirM
VolodymirM
committed
on Aug 9, 2025
committed
on Sep 1, 2025
