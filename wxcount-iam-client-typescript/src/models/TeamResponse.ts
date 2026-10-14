/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TeamResponse {

    code?: string;

    id?: string;

    isBuiltin?: boolean;

    name?: string;

    parentId?: string;

    path?: string;
}

export function instanceOfTeamResponse(value: object): value is TeamResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function TeamResponseFromJSON(json: any): TeamResponse {
    return TeamResponseFromJSONTyped(json, false);
}

export function TeamResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): TeamResponse {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'] == null ? undefined : json['code'],
        'id': json['id'] == null ? undefined : json['id'],
        'isBuiltin': json['isBuiltin'] == null ? undefined : json['isBuiltin'],
        'name': json['name'] == null ? undefined : json['name'],
        'parentId': json['parentId'] == null ? undefined : json['parentId'],
        'path': json['path'] == null ? undefined : json['path'],
    };
}

export function TeamResponseToJSON(json: any): TeamResponse {
    return TeamResponseToJSONTyped(json, false);
}

export function TeamResponseToJSONTyped(value?: TeamResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
        'id': value['id'],
        'isBuiltin': value['isBuiltin'],
        'name': value['name'],
        'parentId': value['parentId'],
        'path': value['path'],
    };
}
