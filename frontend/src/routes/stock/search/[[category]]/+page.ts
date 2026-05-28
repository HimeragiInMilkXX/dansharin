export function load({params, url}) {

    const { category } = params;
    const searchString = url.searchParams.get('searchString')

    return { category: category || null, searchString: searchString || null }

}