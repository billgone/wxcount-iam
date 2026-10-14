/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TeamTreeNodeResponse {

    children?: Array<TeamTreeNodeResponse>;

    code?: string;

    id?: string;

    isBuiltin?: boolean;

    name?: string;

    parentId?: string;

    path?: string;
}

export function instanceOfTeamTreeNodeResponse(value: object): value is TeamTreeNodeResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function TeamTreeNodeResponseFromJSON(json: any): TeamTreeNodeResponse {
    return TeamTreeNodeResponseFromJSONTyped(json, false);
}

export function TeamTreeNodeResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): TeamTreeNodeResponse {
    if (json == null) {
        return json;
    }
    return {

        'children': json['children'] == null ? undefined : ((json['children'] as Array<any>).map(TeamTreeNodeResponseFromJSON)),
        'code': json['code'] == null ? undefined : json['code'],
        'id': json['id'] == null ? undefined : json['id'],
        'isBuiltin': json['isBuiltin'] == null ? undefined : json['isBuiltin'],
        'name': json['name'] == null ? undefined : json['name'],
        'parentId': json['parentId'] == null ? undefined : json['parentId'],
        'path': json['path'] == null ? undefined : json['path'],
    };
}

export function TeamTreeNodeResponseToJSON(json: any): TeamTreeNodeResponse {
    return TeamTreeNodeResponseToJSONTyped(json, false);
}

export function TeamTreeNodeResponseToJSONTyped(value?: TeamTreeNodeResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'children': value['children'] == null ? undefined : ((value['children'] as Array<any>).map(TeamTreeNodeResponseToJSON)),
        'code': value['code'],
        'id': value['id'],
        'isBuiltin': value['isBuiltin'],
        'name': value['name'],
        'parentId': value['parentId'],
        'path': value['path'],
    };
}
