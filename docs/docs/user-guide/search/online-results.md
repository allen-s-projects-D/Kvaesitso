# Online Results

miLauncher integrates with several online services, for example Wikipedia and OpenStreetMap.
Additional online services can be integrated via plugins.

In order to protect your privacy and to avoid unnecessary network traffic, online results are
disabled by default.

To enable online results, you need to enable the "Online results" filter.
You can customize the default filter to always include online results, but keep in mind that this
may have an impact on your privacy, since *all* search queries are sent to external services then.
See [Filters](filters) for more information. 

## Finding cities and regions

Enable **Online results** and the **Places** result type in the launcher search filters to look up named places such as “New York”. City and region lookups use OpenStreetMap's Photon geocoder and do not require device location permission. A result includes its place type, address components, coordinates, and OpenStreetMap attribution; open the result to see its map and expanded details when map display is enabled.

The Photon API endpoint can be changed in **Settings → Search → OpenStreetMap locations → Advanced**. The default public Photon service is intended for reasonable usage and may throttle heavy request volumes; deployments with sustained traffic should use an appropriately provisioned Photon instance. Queries are sent to the configured geocoding service when Online results is enabled.
