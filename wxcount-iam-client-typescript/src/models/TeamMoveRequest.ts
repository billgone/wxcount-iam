/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TeamMoveRequest {

    targetParentId: string;
}

export function instanceOfTeamMoveRequest(value: object): value is TeamMoveRequest {
    const v = value as Record<string, unknown>;
    if (!('targetParentId' in value) || v['targetParentId'] === undefined) return false;
    return true;
}

export function TeamMoveRequestFromJSON(json: any): TeamMoveRequest {
    return TeamMoveRequestFromJSONTyped(json, false);
}

export function TeamMoveRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): TeamMoveRequest {
    if (json == null) {
        return json;
    }
    return {

        'targetParentId': json['targetParentId'],
    };
}

export function TeamMoveRequestToJSON(json: any): TeamMoveRequest {
    return TeamMoveRequestToJSONTyped(json, false);
}

export function TeamMoveRequestToJSONTyped(value?: TeamMoveRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'targetParentId': value['targetParentId'],
    };
}
